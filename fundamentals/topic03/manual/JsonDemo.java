// Topic 3, step 1: using a library WITHOUT Maven (the painful way)
// We want to turn a Java object into JSON, using the Jackson library.

import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonDemo {

    public static void main(String[] args) throws Exception {
        Event event = new Event(42, "Coldplay Live", "Mumbai");

        ObjectMapper mapper = new ObjectMapper();          // from the Jackson library
        String json = mapper.writeValueAsString(event);    // Java object -> JSON text

        System.out.println(json);
    }
}

record Event(int id, String name, String city) { }
