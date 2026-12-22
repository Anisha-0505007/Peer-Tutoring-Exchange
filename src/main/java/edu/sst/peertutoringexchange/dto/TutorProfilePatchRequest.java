package edu.sst.peertutoringexchange.dto;


import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.Set;

public class TutorProfilePatchRequest {
    private String name;
    @JsonSetter(value = "name", nulls = Nulls.FAIL)
    public void setName(String value) { this.name = value; }
    public String getName() { return name; }
    private String email;
    @JsonSetter(value = "email", nulls = Nulls.FAIL)
    public void setEmail(String value) { this.email = value; }
    public String getEmail() { return email; }
    private String description;
    @JsonSetter(value = "description", nulls = Nulls.FAIL)
    public void setDescription(String value) { this.description = value; }
    public String getDescription() { return description; }
    private Set<String> tags;
    @JsonSetter(value = "tags", nulls = Nulls.FAIL)
    public void setTags(Set<String> value) { this.tags = value; }
    public Set<String> getTags() { return tags; }
}
