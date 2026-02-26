package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MessageData {
    private String chatname;
    private String message;
    private Integer message_id;

//    @JsonProperty("timestamp")
//    private String timestamp;

    public MessageData() {
    }

    public MessageData(String name, String message, Integer message_id) {
        this.chatname = name;
        this.message = message;
//        this.timestamp = LocalDateTime.now()
//                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        this.message_id = message_id;
    }

    // Геттеры и сеттеры //todo lombok?
    public String getChatname() {
        return chatname;
    }

    public void setChatname(String chatname) {
        this.chatname = chatname;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

//    public String getTimestamp() {
//        return timestamp;
//    }
//
//    public void setTimestamp(String timestamp) {
//        this.timestamp = timestamp;
//    }
}