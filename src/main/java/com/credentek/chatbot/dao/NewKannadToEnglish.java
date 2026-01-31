package com.credentek.chatbot.dao;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NewKannadToEnglish {

	private static final Map<String, String> kannadaToPhoneticMap = new HashMap<>();
	private static final Map<String, String> kannadaToPhoneticMapMatra = new HashMap<>();

	static {
	    // Fill the map with some common Kannada characters and their phonetic English equivalents

	    kannadaToPhoneticMap.put("ಕ", "ka");
	    kannadaToPhoneticMap.put("ಖ", "kha");
	    kannadaToPhoneticMap.put("ಗ", "ga");
	    kannadaToPhoneticMap.put("ಘ", "gha");
	    kannadaToPhoneticMap.put("ಚ", "cha");
	    kannadaToPhoneticMap.put("ಛ", "chha");
	    kannadaToPhoneticMap.put("ಜ", "ja");
	    kannadaToPhoneticMap.put("ಝ", "jha");
	    kannadaToPhoneticMap.put("ಟ", "ṭa");
	    kannadaToPhoneticMap.put("ಠ", "ṭha");
	    kannadaToPhoneticMap.put("ಡ", "ḍa");
	    kannadaToPhoneticMap.put("ಢ", "ḍha");
	    kannadaToPhoneticMap.put("ತ", "ta");
	    kannadaToPhoneticMap.put("ಥ", "tha");
	    kannadaToPhoneticMap.put("ದ", "da");
	    kannadaToPhoneticMap.put("ಧ", "dha");
	    kannadaToPhoneticMap.put("ನ", "na");
	    kannadaToPhoneticMap.put("ಪ", "pa");
	    kannadaToPhoneticMap.put("ಫ", "pha");
	    kannadaToPhoneticMap.put("ಬ", "ba");
	    kannadaToPhoneticMap.put("ಭ", "bha");
	    kannadaToPhoneticMap.put("ಮ", "ma");
	    kannadaToPhoneticMap.put("ಯ", "ya");
	    kannadaToPhoneticMap.put("ರ", "ra");
	    kannadaToPhoneticMap.put("ಲ", "la");
	    kannadaToPhoneticMap.put("ವ", "va");
	    kannadaToPhoneticMap.put("ಶ", "sha");
	    kannadaToPhoneticMap.put("ಷ", "ṣa");
	    kannadaToPhoneticMap.put("ಸ", "sa");
	    kannadaToPhoneticMap.put("ಹ", "ha");
	    kannadaToPhoneticMap.put("ಳ", "ḷa");
	    kannadaToPhoneticMap.put("ಣ", "ṇa");

	    // Conjunct consonants
	    kannadaToPhoneticMap.put("ಕ್ಷ", "kṣa");
	    kannadaToPhoneticMap.put("ತ್ರ", "tra");
	    kannadaToPhoneticMap.put("ಜ್ಞ", "jña");
	    kannadaToPhoneticMap.put("ಋ", "ṛu");

	    // More conjuncts and combinations as necessary
	    kannadaToPhoneticMap.put("ತ್ತ", "tta");
	    kannadaToPhoneticMap.put("ಕ್ಕ", "kka");
	    kannadaToPhoneticMap.put("ಳ್ಳ", "lla");
	    kannadaToPhoneticMap.put("ಪ್ರ", "pra");
	    kannadaToPhoneticMap.put("ಇಂ", "iṃ");
	    kannadaToPhoneticMap.put("ಱ", "ṟa");
	    kannadaToPhoneticMap.put("ಕೋ", "kō");

	    kannadaToPhoneticMapMatra.put("ಾ", "ā");
	    kannadaToPhoneticMapMatra.put("ಿ", "i");
	    kannadaToPhoneticMapMatra.put("ೀ", "ī");
	    kannadaToPhoneticMapMatra.put("ು", "u");
	    kannadaToPhoneticMapMatra.put("ೂ", "ū");
	    kannadaToPhoneticMapMatra.put("ೃ", "ṝ");
	    kannadaToPhoneticMapMatra.put("ೆ", "e");
	    kannadaToPhoneticMapMatra.put("ೆ", "e");
	    kannadaToPhoneticMapMatra.put("ೈ", "ai");
	    kannadaToPhoneticMapMatra.put("ೊ", "o");
	    kannadaToPhoneticMapMatra.put("ೋ", "ō");
	    kannadaToPhoneticMapMatra.put("ೌ", "au");
	    kannadaToPhoneticMapMatra.put("ಂ", "ṃ");
	    kannadaToPhoneticMapMatra.put("ಃ", "ḥ");
	    kannadaToPhoneticMapMatra.put("್", ""); 
	    kannadaToPhoneticMapMatra.put("ಅ", "a"); 
	    kannadaToPhoneticMapMatra.put("ಆ", "ā"); 
	    kannadaToPhoneticMapMatra.put("ಇ", "i");
	    kannadaToPhoneticMapMatra.put("ಈ", "ī");
	    kannadaToPhoneticMapMatra.put("ಉ", "u");
	    kannadaToPhoneticMapMatra.put("ಊ", "ū");
	    kannadaToPhoneticMapMatra.put("ಎ", "e");
	    kannadaToPhoneticMapMatra.put("ಐ", "ai");
	    kannadaToPhoneticMapMatra.put("ಒ", "o");
	    kannadaToPhoneticMapMatra.put("ಔ", "au");
	    kannadaToPhoneticMapMatra.put(" ", ",");
	    kannadaToPhoneticMapMatra.put("ಂ", "ṃ");

	    // Add more mappings as necessary
	}

	// Function to convert Kannad sentence to Phonetic English
	public static String convertToPhoneticEnglish(String kannadSentence) {
		StringBuilder phoneticSentence = new StringBuilder();

		for (int i = 0; i < kannadSentence.length(); i++) {
			boolean appendA = false;
			String currentChar = String.valueOf(kannadSentence.charAt(i));

			// Handle conjunct consonants (two characters lookahead)
			if (i + 1 < kannadSentence.length()) {
				String nextChar = String.valueOf(kannadSentence.charAt(i + 1));
				String conjunct = currentChar + nextChar;

				if (kannadaToPhoneticMap.containsKey(conjunct)) {
					phoneticSentence.append(kannadaToPhoneticMap.get(conjunct));
					i++;
					// Skip next character as it is part of the conjunct
					appendA = true;
					continue;
				} else {
					String phoneticChar = kannadaToPhoneticMap.get(currentChar);
					String phoneticCharMatra = kannadaToPhoneticMapMatra.get(currentChar);

					if (phoneticChar != null) {
						phoneticSentence.append(phoneticChar);
						appendA = true;
							if (phoneticChar.charAt(phoneticChar.length() - 1) != 'a') {
								appendA = false;
							}

					} else if (phoneticCharMatra != null) {
						phoneticSentence.append(phoneticCharMatra);
					} else {
						phoneticSentence.append(currentChar);
					}

					if (kannadaToPhoneticMapMatra.containsKey(nextChar)) {
						phoneticSentence.append(kannadaToPhoneticMapMatra.get(nextChar));
						i++; // Skip next character as it is part of the conjunct

						continue;
					}
				}

				if (appendA == true) {
					phoneticSentence.append("a");
				}

				// Handle halant (half letter)
				if (currentChar.equals("्")) {
					// Skip the halant, add next consonant without vowel
					continue;
				}
			} else // last letter of word
			{
				String phoneticChar = kannadaToPhoneticMap.get(currentChar);
				if (phoneticChar != null) {
					phoneticSentence.append(phoneticChar);
				} else {
					phoneticSentence.append(currentChar); // if character is not in map, keep as it is
				}
				// phoneticSentence.append("a");
			}

		}

		return phoneticSentence.toString();
	}

	public static String addPhoneticMapIntoFile(Map<String, String> phoneticMap) {

		String str = "Success";
		try {

			if (!phoneticMap.isEmpty()) {

				String filePath = "/home/credentek/Deepak/AI_Model/Language_Files/KannadMap.txt";
				FileWriter fw = new FileWriter(filePath, true);
				BufferedWriter bw = new BufferedWriter(fw);

				for (Map.Entry<String, String> entry : phoneticMap.entrySet()) {
					String phoneticWord = entry.getKey();
					String kannadWord = entry.getValue();
//						System.out.println("Phonetic Word: " + phoneticWord + ", Marathi Word: " + marathiWord);
					bw.write("," + entry);

				}
				// bw.newLine();
				bw.close();
				fw.close();
				str = "Success";
			}
			str = "error";

		} catch (Exception e) {
			str = "error";
			System.out.println(e.toString());

		}
		return str;
	}

	public static List<String> removeCommaFromString(String[] finalPhoneticEnglish) {

		List<String> finalPhoneticEnglishNew = new ArrayList<String>();
		try {
			for (String word : finalPhoneticEnglish) {

				if (!word.isEmpty()) {

					if (word.contains(",") || word.contains(".")) {
						word = word.replaceAll("[.,]", "");
					}
					finalPhoneticEnglishNew.add(word);
				}
			}

		} catch (Exception e) {
			System.out.println(e);
		}
		return finalPhoneticEnglishNew;
	}

	public static void main(String[] args) {

		try {
			String kannadSentence = "ಬಾರದ ಲೋಕಕ್ಕೆ ತೆರಳಿದ ಅಪರ್ಣಾ; ಕವನದ ಮೂಲಕ ದುಃಖ ಹೊರಹಾಕಿದ ಪತಿ ನಾಗರಾಜ್ ವಸ್ತಾರೆ!";

			String phoneticEnglish = convertToPhoneticEnglish(kannadSentence);
			String[] finalPhoneticEnglish = phoneticEnglish.split("[:;,><?\\s\\n]+");
			String[] arrKannadSentence = kannadSentence.split("[:;,><?\\s\\n]+");

			Map<String, String> phoneticMap = new HashMap<>();

			ArrayList<String> newFinalPhoneticEnglish = (ArrayList<String>) removeCommaFromString(finalPhoneticEnglish);
			ArrayList<String> newFinalKannadSentence = (ArrayList<String>) removeCommaFromString(arrKannadSentence);

			System.out.println("\n" + newFinalPhoneticEnglish.size() + "   " + newFinalKannadSentence.size());
			if (newFinalPhoneticEnglish.size() == newFinalKannadSentence.size()) {

				for (int i = 0; i < newFinalPhoneticEnglish.size(); i++) {
					String phoneticWord = newFinalPhoneticEnglish.get(i).trim().replace(".", "").toLowerCase();
					phoneticWord = phoneticWord.replaceAll("[^a-zA-Z0-9]", "");

					if (!newFinalKannadSentence.get(i).matches("^[^a-zA-Z0-9]*$")) {
						continue;
					}

					if (!phoneticWord.isEmpty() && !phoneticWord.matches("\\d+")) {
						phoneticMap.put(phoneticWord,
								newFinalKannadSentence.get(i).replaceAll("[:;!,'\"|><?\\s\\n]+", ""));
					}
				}
			} else {
				System.out.println("\n\n\n   Your kannad sentence length and phonetic string lengh didn't match");
			}

			System.out.println("\nKannad Sentence: " + kannadSentence + "\n");
			System.out.println("New Phonetic English: " + phoneticEnglish + "\n");
			System.out.println("New Phonetic Map: " + phoneticMap);

			addPhoneticMapIntoFile(phoneticMap);

		} catch (Exception ex) {
			System.out.println(ex);
		}
	}

}
