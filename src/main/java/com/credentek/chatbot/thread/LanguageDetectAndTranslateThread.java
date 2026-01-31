package com.credentek.chatbot.thread;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.credentek.chatbot.AiChatBoatApplication;

import net.sf.json.JSONObject;

public class LanguageDetectAndTranslateThread implements Runnable {

	private static final Logger log = LogManager.getLogger(LanguageDetectAndTranslateThread.class);

	private String command;
	private String[] splitSentence;
	Integer languageCd = 0;
	JSONObject percentageJsonData = new JSONObject();

	Map<String, Integer> englishWords = new HashMap<>();

	List<String> englishWNFList = new ArrayList<>();
	List<String> marathiWNFList = new ArrayList<>();
	List<String> hindiWNFList = new ArrayList<>();

	public LanguageDetectAndTranslateThread(String s, Integer languageCd, String[] sentence,
			JSONObject percentageJsonData) {

		this.command = s;
		this.languageCd = languageCd;
		this.splitSentence = sentence;
		this.percentageJsonData = percentageJsonData;
	}

	@Override
	public void run() {

		log.info(Thread.currentThread().getName() + " Start. Command = " + command);

		try {
			int sentenceLength = splitSentence.length;

			if (languageCd == 0) {
				// English
				int englishWordFound = searchInEnglish(splitSentence);
				log.info("In English Search word found : " + englishWordFound);
				double englishPercentage = getPercentage(sentenceLength, englishWordFound);
				log.info("In English Search sentence percentage found : " + englishPercentage + " %");
				percentageJsonData.put("English", englishPercentage + " %");
				log.info("*******************");

			} else if (languageCd == 1) {
				// Marathi
				int marathiWordFound = searchInMarathi(splitSentence);
				log.info("In Marathi Search word found : " + marathiWordFound);
				double marathiPercentage = getPercentage(sentenceLength, marathiWordFound);
				log.info("In Marathi Search sentence percentage found : " + marathiPercentage + " %");
				percentageJsonData.put("Marathi", marathiPercentage + " %");
				log.info("*******************");

			} else if (languageCd == 2) {
				// Hindi
				int hindiWordFound = searchInHindi(splitSentence);
				log.info("In Hindi Search word found : " + hindiWordFound);
				double hindiPercentage = getPercentage(sentenceLength, hindiWordFound);
				log.info("In Hindi Search sentence percentage found : " + hindiPercentage + " %");
				percentageJsonData.put("Hindi", hindiPercentage + " %");
				log.info("*******************");

			} else if (languageCd == 3) {
				// Kannad
				int kannadWordFound = searchInKannad(splitSentence);
				log.info("In Hindi Search word found : " + kannadWordFound);
				double kannadPercentage = getPercentage(sentenceLength, kannadWordFound);
				log.info("In Kannad Search sentence percentage found : " + kannadPercentage + " %");
				percentageJsonData.put("Kannad", kannadPercentage + " %");
				log.info("*******************");

			} else if (languageCd == 4) {
				// Tamil
			} else if (languageCd == 5) {
				// Telugu
			} else if (languageCd == 6) {
				// Bengali
			}

		} catch (Exception e) {
			log.error(e);
		}

	}

	public double getPercentage(int totalLength, int foundLength) {

		log.info("Inside getPercentage() : ");
		double percentage = 0.0;
		try {
			int value = foundLength;
			int total = totalLength;

			percentage = calculatePercentage(value, total);

		} catch (Exception e) {
			log.error("Error In : getPercentage", e);
		}
		return percentage;
	}

	public static double calculatePercentage(int value, int total) {
		if (total == 0) {
			return 0.0;
		}

		double percentage = (double) value / total * 100;
		return percentage;
	}

	private int searchInMarathi(String[] splitSentence) {

		log.info("Inside searchInMarathi() :");

		int foundWords = 0;
		try {
			for (String word : splitSentence) {
				word = (word.toLowerCase().replace(",", "").trim());
				if (AiChatBoatApplication.marathiDataMap.containsKey(word)) {
					// Word found
					foundWords++;
				} else {
					// Word not found
					if (word.matches("[a-zA-Z]+")) {
						marathiWNFList.add(word);
					}
				}
			}
		} catch (Exception e) {
			log.error("Error In : searchInMarathi :", e);
		}

		return foundWords;
	}

	private int searchInHindi(String[] splitSentence) {

		log.info("Inside searchInHindi() :");

		int foundWords = 0;
		try {
			for (String word : splitSentence) {
				// String lowercaseWord = word.toLowerCase();
				word = (word.toLowerCase().replace(",", "").trim());
				if (AiChatBoatApplication.hindiDataMap.containsKey(word)) {
					// Word found
					foundWords++;
				} else {
					// Word not found
					if (word.matches("[a-zA-Z]+")) {
						hindiWNFList.add(word);
					}
				}
			}
		} catch (Exception e) {
			log.error("Error In : searchInHindi :", e);
		}
		return foundWords;
	}

	private int searchInKannad(String[] splitSentence) {

		log.info("Inside searchInKannad() :");

		int foundWords = 0;
		try {
			for (String word : splitSentence) {
				// String lowercaseWord = word.toLowerCase();
				word = (word.toLowerCase().replace(",", "").trim());
				if (AiChatBoatApplication.kannadDataMap.containsKey(word)) {
					// Word found
					foundWords++;
				} else {
					// Word not found
					if (word.matches("[a-zA-Z]+")) {
						hindiWNFList.add(word);
					}
				}
			}
		} catch (Exception e) {
			log.error("Error In : searchInKannad :", e);
		}
		return foundWords;
	}

	private int searchInEnglish(String[] splitSentence) {

		log.info("Inside searchInEnglish() :");

		int foundWords = 0;
		try {
			for (String word : splitSentence) {
				word = (word.toLowerCase().replace(",", "").trim());
				if (AiChatBoatApplication.englishDataMap.containsKey(word)) {
					// Word found
					foundWords++;
				} else {
					// Word not found
					if (word.matches("[a-zA-Z]+")) {
						englishWNFList.add(word);
					}
				}
			}
		} catch (Exception e) {
			log.error("Error In : searchInEnglish :", e);
		}
		return foundWords;
	}
}
