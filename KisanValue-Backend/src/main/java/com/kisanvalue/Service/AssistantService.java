package com.kisanvalue.Service;

import com.kisanvalue.dto.AssistantChatResponse;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AssistantService {
    public AssistantChatResponse answer(String question) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("question is required");
        }
        String text = question.toLowerCase(Locale.ROOT);
        String answer;

        if (containsAny(text, "wheat", "gehun", "गेहूं", "गेहूँ")) {
            answer = "गेहूं के लिए बुवाई से पहले मिट्टी की जांच कराएं, प्रमाणित स्थानीय किस्म चुनें और बुवाई का समय जिले की कृषि सलाह से मिलाएं। सिंचाई और उर्वरक की मात्रा मिट्टी-जांच के अनुसार रखें।";
        } else if (containsAny(text, "rain", "barish", "baarish", "बारिश", "वर्षा")) {
            answer = "बारिश से पहले खेत की जल-निकासी साफ रखें। भारी बारिश के समय छिड़काव और कटाई टालें, कटी फसल को सुरक्षित ढकें और स्थानीय मौसम चेतावनी देखते रहें।";
        } else if (containsAny(text, "mandi", "rate", "price", "bhav", "मंडी", "भाव", "दाम")) {
            answer = "मंडी भाव फसल, गुणवत्ता और तारीख के अनुसार बदलते हैं। यहां दिखने वाले भाव केवल संकेतात्मक demo data हैं; बेचने से पहले नजदीकी APMC मंडी से आज का भाव सत्यापित करें।";
        } else if (containsAny(text, "disease", "leaf", "patta", "rog", "रोग", "पत्ता", "पीला")) {
            answer = "पत्तियों की समस्या की स्पष्ट तस्वीर लें और प्रभावित पौधे अलग रखें। केवल रंग देखकर दवा न डालें; नजदीकी कृषि विज्ञान केंद्र (KVK) या कृषि अधिकारी से रोग की पुष्टि कराकर ही उपचार करें।";
        } else if (containsAny(text, "fertilizer", "fertiliser", "khad", "urea", "उर्वरक", "खाद")) {
            answer = "खाद की मात्रा मिट्टी की जांच, फसल और अवस्था के अनुसार तय करें। संतुलित पोषण अपनाएं और बिना सलाह के अतिरिक्त यूरिया या कीटनाशक का प्रयोग न करें।";
        } else if (containsAny(text, "irrigation", "water", "pani", "sinchai", "पानी", "सिंचाई")) {
            answer = "सिंचाई फसल की अवस्था, मिट्टी की नमी और मौसम देखकर करें। खेत में जलभराव न होने दें; पानी की कमी या अधिकता दिखे तो स्थानीय कृषि सलाह लें।";
        } else {
            answer = "मैं फसल, मौसम, मंडी, सिंचाई और खाद से जुड़े सामान्य खेती सुझाव दे सकता हूं। अपनी फसल, जिला और समस्या बताएं। यह नियम-आधारित सहायक है; महत्वपूर्ण निर्णय से पहले KVK या कृषि अधिकारी की सलाह लें।";
        }

        return new AssistantChatResponse(answer, "rule-based-farming-guidance");
    }

    private boolean containsAny(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) return true;
        }
        return false;
    }
}
