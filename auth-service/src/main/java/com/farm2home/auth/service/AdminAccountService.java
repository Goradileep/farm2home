package com.farm2home.auth.service;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Admin accounts are kept in password.properties (username=password).
 * The file is re-read on every login so edits apply without restarting.
 */
@Service
public class AdminAccountService {

	private static final Logger log = LoggerFactory.getLogger(AdminAccountService.class);

	private final Path file;

	public AdminAccountService(@Value("${farm2home.admin.password-file}") String file) {
		this.file = Path.of(file).toAbsolutePath();
		if (Files.exists(this.file)) {
			log.info("Admin accounts are read from {}", this.file);
		} else {
			log.error("Admin password file {} not found - admin login will fail until it is created", this.file);
		}
	}

	public boolean isValid(String username, String password) {
		Properties accounts = new Properties();
		try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			accounts.load(in);
		} catch (IOException e) {
			log.error("Cannot read admin password file {}: {}", file, e.getMessage());
			return false;
		}
		String expected = accounts.getProperty(username.trim());
		if (expected == null) {
			return false;
		}
		// constant-time comparison
		return MessageDigest.isEqual(expected.trim().getBytes(StandardCharsets.UTF_8),
				password.getBytes(StandardCharsets.UTF_8));
	}
}
