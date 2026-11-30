package com.booking;

import com.fasterxml.jackson.databind.ObjectMapper;

// Same program as fundamentals/topic03/manual, but Maven fetches the jars.
public class JsonDemo {

    public static void main(String[] args) throws Exception {
        Event event = new Event(42, "Coldplay Live", "Mumbai");

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(event);

        System.out.println(json);
    }

    record Event(int id, String name, String city) { }
}
