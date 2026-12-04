package com.farm2home.product.service;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * "Auto resolution" for product photos: whatever the admin uploads (phone photo, PNG, small or huge),
 * the result is a consistent JPEG:
 * <ol>
 * <li>rotated upright using the photo's EXIF orientation (phone photos),</li>
 * <li>transparent areas filled white,</li>
 * <li>centre-cropped to 4:3 so every product card looks the same,</li>
 * <li>scaled down to at most 800 x 600 with high-quality multi-step resampling,</li>
 * <li>saved as JPEG (quality 85%).</li>
 * </ol>
 */
@Component
public class ImageProcessor {

	public static final int TARGET_WIDTH = 800;
	public static final int TARGET_HEIGHT = 600;
	private static final int MIN_SIDE = 100;
	private static final long MAX_PIXELS = 50_000_000L; // protects memory against "decompression bombs"
	private static final float JPEG_QUALITY = 0.85f;

	public record Result(byte[] jpeg, int width, int height) {
	}

	public Result process(byte[] input) {
		try {
			BufferedImage source = read(input);
			BufferedImage upright = toRgbUpright(source, jpegOrientation(input));
			BufferedImage cropped = cropTo4by3(upright);
			int outW = Math.min(TARGET_WIDTH, cropped.getWidth());
			int outH = Math.round(outW * 3f / 4f);
			BufferedImage resized = resize(cropped, outW, outH);
			return new Result(writeJpeg(resized), outW, outH);
		} catch (IOException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the image file");
		}
	}

	private static BufferedImage read(byte[] input) throws IOException {
		try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(input))) {
			Iterator<ImageReader> readers = in == null ? null : ImageIO.getImageReaders(in);
			if (readers == null || !readers.hasNext()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Unsupported image type. Please upload a JPG, PNG, GIF or BMP image");
			}
			ImageReader reader = readers.next();
			try {
				reader.setInput(in, true, true);
				int w = reader.getWidth(0);
				int h = reader.getHeight(0);
				if ((long) w * h > MAX_PIXELS) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image is too large (max 50 megapixels)");
				}
				if (w < MIN_SIDE || h < MIN_SIDE) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"Image is too small (" + w + "x" + h + "). Please use at least " + MIN_SIDE + "x" + MIN_SIDE);
				}
				return reader.read(0);
			} finally {
				reader.dispose();
			}
		}
	}

	/** Converts to RGB on a white background and applies the EXIF orientation (1-8). */
	private static BufferedImage toRgbUpright(BufferedImage src, int orientation) {
		int w = src.getWidth();
		int h = src.getHeight();
		boolean swap = orientation >= 5 && orientation <= 8;
		// AffineTransform(m00, m10, m01, m11, m02, m12): x' = m00*x + m01*y + m02, y' = m10*x + m11*y + m12
		AffineTransform t = switch (orientation) {
			case 2 -> new AffineTransform(-1, 0, 0, 1, w, 0);   // mirror horizontal
			case 3 -> new AffineTransform(-1, 0, 0, -1, w, h);  // rotate 180
			case 4 -> new AffineTransform(1, 0, 0, -1, 0, h);   // mirror vertical
			case 5 -> new AffineTransform(0, 1, 1, 0, 0, 0);    // transpose
			case 6 -> new AffineTransform(0, 1, -1, 0, h, 0);   // rotate 90 clockwise
			case 7 -> new AffineTransform(0, -1, -1, 0, h, w);  // transverse
			case 8 -> new AffineTransform(0, -1, 1, 0, 0, w);   // rotate 90 anti-clockwise
			default -> new AffineTransform();
		};
		BufferedImage dst = new BufferedImage(swap ? h : w, swap ? w : h, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = dst.createGraphics();
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, dst.getWidth(), dst.getHeight());
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.drawImage(src, t, null);
		g.dispose();
		return dst;
	}

	private static BufferedImage cropTo4by3(BufferedImage img) {
		int w = img.getWidth();
		int h = img.getHeight();
		if (w * 3 > h * 4) { // too wide
			int cw = Math.round(h * 4f / 3f);
			return img.getSubimage((w - cw) / 2, 0, cw, h);
		}
		int ch = Math.round(w * 3f / 4f); // too tall
		return img.getSubimage(0, (h - ch) / 2, w, ch);
	}

	/** Halves the size step by step, then a final bicubic pass - much sharper than one big jump. */
	private static BufferedImage resize(BufferedImage src, int tw, int th) {
		BufferedImage current = src;
		int w = src.getWidth();
		int h = src.getHeight();
		do {
			w = Math.max(tw, w / 2);
			h = Math.max(th, h / 2);
			BufferedImage next = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = next.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.drawImage(current, 0, 0, w, h, null);
			g.dispose();
			current = next;
		} while (w != tw || h != th);
		return current;
	}

	private static byte[] writeJpeg(BufferedImage img) throws IOException {
		ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (ImageOutputStream ios = ImageIO.createImageOutputStream(out)) {
			writer.setOutput(ios);
			ImageWriteParam param = writer.getDefaultWriteParam();
			param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
			param.setCompressionQuality(JPEG_QUALITY);
			writer.write(null, new IIOImage(img, null, null), param);
		} finally {
			writer.dispose();
		}
		return out.toByteArray();
	}

	// ---------- minimal EXIF orientation reader (JPEG APP1 / TIFF IFD0, tag 0x0112) ----------

	static int jpegOrientation(byte[] b) {
		if (b.length < 4 || (b[0] & 0xFF) != 0xFF || (b[1] & 0xFF) != 0xD8) {
			return 1; // not a JPEG
		}
		int i = 2;
		while (i + 4 <= b.length) {
			if ((b[i] & 0xFF) != 0xFF) {
				return 1;
			}
			int marker = b[i + 1] & 0xFF;
			int len = ((b[i + 2] & 0xFF) << 8) | (b[i + 3] & 0xFF);
			if (marker == 0xDA || len < 2) {
				return 1; // start of image data - no EXIF found
			}
			if (marker == 0xE1 && i + 10 <= b.length && b[i + 4] == 'E' && b[i + 5] == 'x' && b[i + 6] == 'i'
					&& b[i + 7] == 'f') {
				return tiffOrientation(b, i + 10, Math.min(b.length, i + 2 + len));
			}
			i += 2 + len;
		}
		return 1;
	}

	private static int tiffOrientation(byte[] b, int start, int end) {
		if (start + 8 > end) {
			return 1;
		}
		boolean little = b[start] == 'I' && b[start + 1] == 'I';
		long ifdOffset = readInt(b, start + 4, little);
		if (ifdOffset < 8 || start + ifdOffset + 2 > end) {
			return 1;
		}
		int ifd = (int) (start + ifdOffset);
		int count = readShort(b, ifd, little);
		for (int k = 0; k < count; k++) {
			int entry = ifd + 2 + k * 12;
			if (entry + 12 > end) {
				break;
			}
			if (readShort(b, entry, little) == 0x0112) {
				int value = readShort(b, entry + 8, little);
				return value >= 1 && value <= 8 ? value : 1;
			}
		}
		return 1;
	}

	private static int readShort(byte[] b, int i, boolean little) {
		return little ? (b[i] & 0xFF) | ((b[i + 1] & 0xFF) << 8) : ((b[i] & 0xFF) << 8) | (b[i + 1] & 0xFF);
	}

	private static long readInt(byte[] b, int i, boolean little) {
		return little
				? (b[i] & 0xFFL) | ((b[i + 1] & 0xFFL) << 8) | ((b[i + 2] & 0xFFL) << 16) | ((b[i + 3] & 0xFFL) << 24)
				: ((b[i] & 0xFFL) << 24) | ((b[i + 1] & 0xFFL) << 16) | ((b[i + 2] & 0xFFL) << 8) | (b[i + 3] & 0xFFL);
	}
}
