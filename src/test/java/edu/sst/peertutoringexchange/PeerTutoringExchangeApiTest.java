package edu.sst.peertutoringexchange;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:peer-tutoring-exchange;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class PeerTutoringExchangeApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private long create(String path, String body) throws Exception {
        String result = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(result).get("id").asLong();
    }

    @Test void completeWorkflow() throws Exception {
        long p = create("/api/profiles", "{\"name\":\"Asha Rao\",\"email\":\"asha@example.test\",\"description\":\"Teaches Java to beginners\",\"tags\":[\"java\"]}");
        long i = create("/api/listings", "{\"title\":\"Java collections practice\",\"description\":\"Beginner exercises on lists and maps\",\"tags\":[\"collections\"],\"ownerId\":1}".replace("\"ownerId\":1", "\"ownerId\":" + p));
        String profile = "/api/profiles/" + p;
        String listing = "/api/listings/" + i;
        mvc.perform(get("/api/profiles")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(p));
        mvc.perform(get("/api/listings")).andExpect(status().isOk()).andExpect(jsonPath("$[0].ownerId").value(p));
        mvc.perform(get(profile)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("asha@example.test"));
        mvc.perform(get(listing)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Java collections practice"));
        mvc.perform(put(profile).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Asha Rao\",\"email\":\"asha@example.test\",\"description\":\"Teaches Java to beginners\",\"tags\":[\"java\"]}")).andExpect(status().isOk());
        mvc.perform(put(listing).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Java collections practice\",\"description\":\"Beginner exercises on lists and maps\",\"tags\":[\"collections\"],\"ownerId\":1}".replace("\"ownerId\":1", "\"ownerId\":" + p))).andExpect(status().isOk());
        mvc.perform(patch(profile).contentType(MediaType.APPLICATION_JSON).content("{\"description\":\"Updated profile\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Updated profile"))
            .andExpect(jsonPath("$.email").value("asha@example.test"));
        mvc.perform(patch(listing).contentType(MediaType.APPLICATION_JSON).content("{\"description\":\"Updated listing\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Updated listing"))
            .andExpect(jsonPath("$.ownerId").value(p)).andExpect(jsonPath("$.title").value("Java collections practice"));
        mvc.perform(get("/api/profiles/search").param("tag", "JAVA"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/search").param("tag", "absent"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/profiles/search").param("tag", "absent"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/listings/by-owner/" + p))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Asha Rao\",\"email\":\"ASHA@EXAMPLE.TEST\",\"description\":\"Teaches Java to beginners\",\"tags\":[\"java\"]}"))
            .andExpect(status().isConflict());
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"email\":\"asha@example.test\",\"description\":\"Teaches Java to beginners\",\"tags\":[\"java\"]}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Java collections practice\",\"description\":\"Beginner exercises on lists and maps\",\"tags\":[\"collections\"],\"ownerId\":999999}"))
            .andExpect(status().isNotFound());
        mvc.perform(patch(profile).contentType(MediaType.APPLICATION_JSON).content("{\"description\":null}"))
            .andExpect(status().isBadRequest());
    }
}
