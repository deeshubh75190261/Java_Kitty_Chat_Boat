package com.credentek.chatbot;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.credentek.chatbot.thread.LanguageMapCleanAndLoadThread;

@SpringBootApplication
public class AiChatBoatApplication {

	private static final Logger log = LogManager.getLogger(AiChatBoatApplication.class);

	// Global map to store collected data
	public static Map<String, String> marathiDataMap = new ConcurrentHashMap<>();
	public static Map<String, String> hindiDataMap = new ConcurrentHashMap<>();
	public static Map<String, String> kannadDataMap = new ConcurrentHashMap<>();
	public static Map<String, String> tamilDataMap = new ConcurrentHashMap<>();
	public static Map<String, String> teluguDataMap = new ConcurrentHashMap<>();
	public static Map<String, String> bengaliDataMap = new ConcurrentHashMap<>();
	public static Map<String, String> englishDataMap = new ConcurrentHashMap<>();
//	private String language = "";

	public static void main(String[] args) {

		SpringApplication.run(AiChatBoatApplication.class, args);

		String releaseDate = "17 July 2024";
		String releaseVersion = "1.0.0";

		log.info("*********************************************");
		log.info("Kitty Chat Boat Translator Service Start Successfully.");
		log.info("releaseDate :" + releaseDate);
		log.info("releaseVersion :" + releaseVersion);
		log.info("*********************************************");

		ExecutorService executor = null;

		while (true) {
			executor = Executors.newFixedThreadPool(5);
			// Adjust loop to run multiple threads
			for (int i = 0; i < 7; i++) {

				Map<String, String> dataMap = new ConcurrentHashMap<>();
				String language;

				switch (i) {
				case 0:
					dataMap = marathiDataMap;
					language = "Marathi";
					break;
				case 1:
					dataMap = hindiDataMap;
					language = "Hindi";
					break;
				case 2:
					dataMap = kannadDataMap;
					language = "Kannad";
					break;
				case 3:
					dataMap = tamilDataMap;
					language = "Tamil";
					break;
				case 4:
					dataMap = teluguDataMap;
					language = "Telugu";
					break;
				case 5:
					dataMap = bengaliDataMap;
					language = "Bengali";
					break;
				case 6:
					dataMap = englishDataMap;
					language = "English";
					break;
				default:
					throw new IllegalArgumentException("Invalid language index: " + i);
				}

				Runnable worker = new LanguageMapCleanAndLoadThread("CleanAndLoad", language, dataMap);
				executor.execute(worker);
			}

			// Shutdown executor after submitting tasks
			executor.shutdown();

			// Wait for all tasks to finish
			while (!executor.isTerminated()) {
				// Optional: You can add a delay here if needed
			}

			log.info("Finished all threads");

			// Print collected data from the global map
			log.info("Collected data:");
			log.info("Marathi Data Size : " + marathiDataMap.size());
			log.info("Hindi Data Size : " + hindiDataMap.size());
			log.info("Kannad Data Size : " + kannadDataMap.size());
			log.info("Tamil Data Size : " + tamilDataMap.size());
			log.info("Telagu Data Size : " + teluguDataMap.size());
			log.info("Bangali Data Size : " + bengaliDataMap.size());
			log.info("English Data Size : " + englishDataMap.size());

			try {
				Thread.sleep(1000 * 60 * 2);
			} catch (Exception e) {
				log.info(e);
			}
		}
	}
}
