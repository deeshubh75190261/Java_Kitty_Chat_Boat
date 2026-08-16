package com.credentek.chatbot.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import com.credentek.chatbot.AiChatBoatApplication;
import com.credentek.chatbot.thread.LanguageDetectAndTranslateThread;

import net.sf.json.JSONObject;

@Service
@Scope("prototype")
public class SplitSentenceService {

	public static final Logger log = LogManager.getLogger(SplitSentenceService.class);

	Map<String, Integer> englishWords = new HashMap<>();
	Map<String, Integer> marathiWords = new HashMap<>();
	Map<String, Integer> hindiWords = new HashMap<>();

	Map<String, String> marathiMapWords = new HashMap<>();
	Map<String, String> kannadMapWords = new HashMap<>();

	List<String> englishWNFList = new ArrayList<>();
	List<String> marathiWNFList = new ArrayList<>();
	List<String> hindiWNFList = new ArrayList<>();

//	public void loadAllLists() {
//
//		englishWords = loadEnglishLanguageFileData();
//
//		marathiWords = loadMarathiLanguageFileData();
//
//		hindiWords = loadHindiLanguageFileData();
//
//		marathiMapWords = loadMarathiMapLanguageFileData();
//	}

	public void clearAllWNFLists() {
		englishWNFList.clear();
		marathiWNFList.clear();
		hindiWNFList.clear();
	}

	public JSONObject searchLanguageOnSentence(String[] splitSentence) {

		log.info("Inside searchLanguageOnSentence() : ");

		clearAllWNFLists();
		JSONObject percentageJsonData = new JSONObject();

		try {

			//Multithreading start for desired languages
			ExecutorService executor = Executors.newFixedThreadPool(5);

			for (int i = 0; i < 4; i++) {

				Runnable r = new LanguageDetectAndTranslateThread("LanguageDetectAndTranslate", i, splitSentence,
						percentageJsonData);
				executor.execute(r);
			}

			executor.shutdown();
			while (!executor.isTerminated()) {// Optional: You can add a delay here if needed
			}

			String finalLanguage = foundHigherLanguage(percentageJsonData);
//			addWNFInFile(finalLanguage);
			String sentence = "";
			if (!"English".equals(finalLanguage)) {
				sentence = detectedLanguageText(finalLanguage, splitSentence);
				percentageJsonData.put("Sentence in Deteteced Language", sentence);
			} else {
				percentageJsonData.put("Sentence in Deteteced Language", String.join(" ", splitSentence));
			}

		} catch (Exception e) {
			log.error("Error In : searchLanguageOnSentence", e);
		}
		return percentageJsonData;
	}

	private String foundHigherLanguage(JSONObject languageWithPercentage) {

		log.info("Inside foundHigherLanguage() :");
		String highestLanguage = "";
		try {

			Iterator<String> keys = languageWithPercentage.keys();

			double highestScore = -1;

			while (keys.hasNext()) {
				String key = keys.next();
				String value = languageWithPercentage.optString(key);
				double score = parsePercentage((value == null || value.isEmpty()) ? "0.0" : value);

				if (score > highestScore) {
					highestScore = score;
					highestLanguage = key;
				}
			}

			log.info(highestLanguage + " has the highest score of " + highestScore + " %.");

		} catch (Exception e) {
			log.error("Error In : foundHigherLanguage :", e);
		}
		return highestLanguage;
	}

	public String detectedLanguageText(String languageString, String[] splitSentence) {

		StringBuffer sb = new StringBuffer();
		try {

			if ("Marathi".equals(languageString)) {

				for (String str : splitSentence) {

					if (AiChatBoatApplication.marathiDataMap.containsKey(str)) {

						sb.append(AiChatBoatApplication.marathiDataMap.get(str)).append(" ");

					} else {
						sb.append("-").append(" ");
					}
				}
			} else if ("Hindi".equals(languageString)) {

				for (String str : splitSentence) {

					if (AiChatBoatApplication.hindiDataMap.containsKey(str)) {

						sb.append(AiChatBoatApplication.hindiDataMap.get(str)).append(" ");

					} else {
						sb.append("-").append(" ");
					}
				}
			} else if ("Kannad".equals(languageString)) {

				for (String str : splitSentence) {

					if (AiChatBoatApplication.kannadDataMap.containsKey(str)) {

						sb.append(AiChatBoatApplication.kannadDataMap.get(str)).append(" ");

					} else {
						sb.append("-").append(" ");
					}
				}
			} else if ("Tamil".equals(languageString)) {

				for (String str : splitSentence) {

					if (AiChatBoatApplication.tamilDataMap.containsKey(str)) {

						sb.append(AiChatBoatApplication.tamilDataMap.get(str)).append(" ");

					} else {
						sb.append("-").append(" ");
					}
				}
			} else if ("Telugu".equals(languageString)) {

				for (String str : splitSentence) {

					if (AiChatBoatApplication.teluguDataMap.containsKey(str)) {

						sb.append(AiChatBoatApplication.teluguDataMap.get(str)).append(" ");

					} else {
						sb.append("-").append(" ");
					}
				}
			} else if ("Bengali".equals(languageString)) {

				for (String str : splitSentence) {

					if (AiChatBoatApplication.bengaliDataMap.containsKey(str)) {

						sb.append(AiChatBoatApplication.bengaliDataMap.get(str)).append(" ");

					} else {
						sb.append("-").append(" ");
					}
				}
			}

		} catch (Exception e) {
			System.out.println(e);
		}

		return sb.toString();
	}

	private static double parsePercentage(String percentage) {
		return Double.parseDouble(percentage.replace("%", "").trim());
	}

	private Map<String, String> loadMarathiMapLanguageFileData() {
		log.info("Inside loadMarathiMapLanguageFileData() :");
		Map<String, String> marathiMapWords = new HashMap<>();

		try {
			String filePath = "D:\\Laptop Backup\\Eclips\\Deepak_Workspace\\MarathiMap.txt";
			FileInputStream fis = new FileInputStream(filePath);
			InputStreamReader isr = new InputStreamReader(fis);
			BufferedReader br = new BufferedReader(isr);

			String line;
			while ((line = br.readLine()) != null) {
				String[] values = line.split(",");
				for (String value : values) {
					if (!value.isEmpty()) {
						String word = value.trim();
						String[] entry = word.split("=");
						if (!marathiMapWords.containsKey(entry[0])) {
							marathiMapWords.put(entry[0], entry[1]);
						} else {
							log.warn("Duplicate word found in MarathiMap.Txt : " + word);
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("Error In : loadMarathiMapLanguageFileData :", e);
		}

		return marathiMapWords;
	}

	private Map<String, String> loadKannadMapLanguageFileData() {
		log.info("Inside loadKannadMapLanguageFileData() :");
		Map<String, String> kannadMapWords = new HashMap<>();

		try {
			String filePath = "E:/Eclips Projects/Language_Files/KannadMap.txt";
			FileInputStream fis = new FileInputStream(filePath);
			InputStreamReader isr = new InputStreamReader(fis);
			BufferedReader br = new BufferedReader(isr);

			String line;
			while ((line = br.readLine()) != null) {
				String[] values = line.split(",");
				for (String value : values) {
					if (!value.isEmpty()) {
						String word = value.trim();
						String[] entry = word.split("=");
						if (!kannadMapWords.containsKey(entry[0])) {
							kannadMapWords.put(entry[0], entry[1]);
						} else {
							log.warn("Duplicate word found in KannadMap.Txt : " + word);
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("Error In : loadKannadMapLanguageFileData :", e);
		}

		return kannadMapWords;
	}

	public Map<String, String> loadLanguageMap(String language) {

		log.info("Inside loadLanguageMap() :");
		String remarks = "Success";
		Map<String, String> loadMap = new HashMap<>();

		if ("Marathi".equals(language)) {
			loadMap = loadMarathiMapLanguageFileData();
		} else if ("Hindi".equals(language)) {

		} else if ("Kannad".equals(language)) {
			loadMap = loadKannadMapLanguageFileData();
		} else if ("Tamil".equals(language)) {

		} else if ("Telagu".equals(language)) {

		} else if ("Bangali".equals(language)) {

		} else if ("English".equals(language)) {
			loadMap = loadEnglishLanguageFileData();
		} else {
			remarks = "Input language is not valid.";
		}

		return loadMap;

	}

	public String removeDuplicatesFromMarathiMapFile(String language) {

		log.info("Inside removeDuplicatesFromMarathiMapFile() :");

		String filePath = "";
		String remarks = "Success";
		try {
			filePath = "E:/Eclips Projects/Language_Files/MarathiMap.txt";
			FileInputStream fis = new FileInputStream(filePath);
			InputStreamReader isr = new InputStreamReader(fis);
			BufferedReader br = new BufferedReader(isr);

			String line;
			while ((line = br.readLine()) != null) {
				String[] words = line.split(",");
				for (String word : words) {
					if (!word.isEmpty() && !word.matches("\\d+")) {
						String[] entry = word.split("=");

						marathiMapWords.put(entry[0], entry[1]);

					}
				}
			}
		} catch (IOException e) {
			remarks = "Error";
			log.info("Error In : removeDuplicatesFromMarathiMapFile in BufferedReader : ", e);
		}

		try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
			for (Map.Entry<String, String> entry : marathiMapWords.entrySet()) {
				bw.write(entry.toString());
				bw.write(",");
			}
		} catch (IOException e) {
			remarks = "Error";
			log.info("Error In : removeDuplicatesFromMarathiMapFile in BufferedWriter  : ", e);
		}
		return remarks;
	}

	public String removeDuplicatesFromKannadMapFile(String language) {

		log.info("Inside removeDuplicatesFromKannadMapFile() :");

		String filePath = "";
		String remarks = "Success";
		try {
			filePath = "E:/Eclips Projects/Language_Files/KannadMap.txt";
			FileInputStream fis = new FileInputStream(filePath);
			InputStreamReader isr = new InputStreamReader(fis);
			BufferedReader br = new BufferedReader(isr);

			String line;
			while ((line = br.readLine()) != null) {
				String[] words = line.split(",");
				for (String word : words) {
					if (!word.isEmpty() && !word.matches("\\d+")) {
						String[] entry = word.split("=");

						kannadMapWords.put(entry[0], entry[1]);

					}
				}
			}
		} catch (IOException e) {
			remarks = "Error";
			log.info("Error In : removeDuplicatesFromKannadMapFile in BufferedReader : ", e);
		}

		try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
			for (Map.Entry<String, String> entry : kannadMapWords.entrySet()) {
				bw.write(entry.toString());
				bw.write(",");
			}
		} catch (IOException e) {
			remarks = "Error";
			log.info("Error In : removeDuplicatesFromKannadMapFile in BufferedWriter  : ", e);
		}
		return remarks;
	}

	public String removeDuplicatesFromMapFile(String language) {

		log.info("Inside removeDuplicatesFromMapFile() :");
		String remarks = "Success";

		try {

			if ("Marathi".equals(language)) {
				remarks = removeDuplicatesFromMarathiMapFile(language);
			} else if ("Hindi".equals(language)) {

			} else if ("Kannad".equals(language)) {
				remarks = removeDuplicatesFromKannadMapFile(language);
			} else if ("Tamil".equals(language)) {

			} else if ("Telagu".equals(language)) {

			} else if ("Bangali".equals(language)) {

			} else if ("English".equals(language)) {
				remarks = removeDuplicatesFromEnglishFile(language);
			} else {
				remarks = "Input language is not valid.";
			}
		} catch (Exception e) {
			log.error("Error in : removeDuplicatesFromMapFile()" + e);
		}
		return remarks;
	}

	public String removeDuplicatesFromEnglishFile(String language) {

		log.info("Inside removeDuplicatesFromEnglishFile() :");

		Set<String> uniqueWords = new HashSet<>();
		String filePath = "";
		String remarks = "Success";
		Boolean flow = false;

		if ("English".equals(language)) {

			filePath = "E:/Eclips Projects/Language_Files/English.txt";
			flow = true;
		} else {
			flow = false;
			remarks = "Input language is not valid.";
		}

		if (flow) {

			try {
				FileInputStream fis = new FileInputStream(filePath);
				InputStreamReader isr = new InputStreamReader(fis);
				BufferedReader br = new BufferedReader(isr);

				String line;
				while ((line = br.readLine()) != null) {
					String[] words = line.split(",");
					for (String word : words) {
						word = (word.toLowerCase().trim());
						word = word.replaceAll("[^a-zA-Z0-9]", "");
						if (!word.isEmpty() && !word.matches("\\d+")) {
							uniqueWords.add(word);
						}
					}
				}
			} catch (IOException e) {
				log.info("Error In : removeDuplicatesFromEnglishFile in BufferedReader : ", e);
			}

			try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
				for (String word : uniqueWords) {
					bw.write(word);
					bw.write(",");
				}
			} catch (IOException e) {
				log.info("Error In : removeDuplicatesFromEnglishFile in BufferedWriter  : ", e);
			}
		}
		return remarks;
	}

	private Map<String, String> loadEnglishLanguageFileData() {

		log.info("Inside loadEnglishLanguageFileData() :");

		Map<String, String> englishWords = new HashMap<>();
		try {
			String filePath = "E:/Eclips Projects/Language_Files/English.txt";
			FileInputStream fis = new FileInputStream(filePath);
			InputStreamReader isr = new InputStreamReader(fis);
			BufferedReader br = new BufferedReader(isr);

			String line;
			while ((line = br.readLine()) != null) {
				String[] values = line.split(",");
				for (String value : values) {
					String word = value.trim();
					if (!englishWords.containsKey(word)) {
//						int hashCode = value.hashCode();
						englishWords.put(word, "");
					}
				}
			}
		} catch (Exception e) {
			log.error("Error In : loadEnglishLanguageFileData :", e);
		}

		return englishWords;
	}

	// To do for remove last comma from file and then append string
//	private void appendWordToEnglishFile(String word) {
//	    log.info("Inside appendWordToEnglishFile() :");
//
//	    try {
//	        String filePath = "E:/Eclips Projects/Language_Files/English.txt";
//	        FileWriter fw = new FileWriter(filePath, true);
//	        BufferedWriter bw = new BufferedWriter(fw);
//
//	        // Check if the file is empty
//	        File file = new File(filePath);
//	        boolean fileEmpty = file.length() == 0;
//
//	        // If the file is not empty, check the last character
//	        if (!fileEmpty) {
//	            RandomAccessFile raf = new RandomAccessFile(file, "rw");
//	            raf.seek(raf.length() - 1);
//	            int lastChar = raf.read();
//	            raf.close();
//	            if (lastChar != ',') {
//	                bw.write(",");
//	            }
//	        }
//
//	        bw.write(word);
//	        bw.close();
//	        fw.close();
//	        log.info("Word appended in to file English.txt : " + word);
//	    } catch (IOException e) {
//	        log.error("Error while appending word to file in appendWordToEnglishFile :", e);
//	    }
//	}

}
