package com.credentek.chatbot.thread;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.credentek.chatbot.AiChatBoatApplication;
import com.credentek.chatbot.service.SplitSentenceService;

public class LanguageMapCleanAndLoadThread implements Runnable {

	private static final Logger log = LogManager.getLogger(LanguageMapCleanAndLoadThread.class);

	private String command;
	private Map<String, String> dataMap;
	private String language;

	public LanguageMapCleanAndLoadThread(String s, String language, Map<String, String> dataMap) {
		this.command = s;
		this.dataMap = dataMap;
		this.language = language;
	}

	@Override
	public void run() {

		log.info(Thread.currentThread().getName() + " Start. Command = " + command);
		
		try {
			// After task completion, store data in the global map
			String remarks = new SplitSentenceService().removeDuplicatesFromMapFile(language);

			log.info("Duplicate data removed from " + language + " text file: " + remarks);

			dataMap.putAll(new SplitSentenceService().loadLanguageMap(language));

		} catch (Exception e) {
			log.error(e);
		}
	}

	@Override
	public String toString() {
		return this.command;
	}
}
