package sentia.aryamba.clinic_mgmt.modules.appconfig;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConfigService {

    private final ConfigStorageProperties props;
    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    // LOAD CONFIG → returns array
    public List<Map<String, Object>> loadConfig() {
        try {
            File file = new File(props.getFullPath());
            if (!file.exists()) return List.of(); // empty array

            // If file is missing or empty → return empty list
            if (!file.exists() || file.length() == 0) {
                return new ArrayList<>();
            }

            return mapper.readValue(file, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Error reading config: " + e.getMessage(), e);
        }
    }


    public void updatePartialConfigNew(Map<String, Object> input) {
        try {

            // ----- 2. Load config -----
            List<Map<String, Object>> configList = loadConfig();
            if (configList == null || configList.isEmpty()) {
                throw new RuntimeException("Config file is empty or invalid");
            }


            // ----- 1. Validate top-level JSON -----
            if (!input.containsKey("section") || !input.containsKey("name") || !input.containsKey("selectedValue")) {
                throw new IllegalArgumentException("JSON must contain 'section' and 'name' and 'selectedValue'");
            }

            String sectionName = (String) input.get("section");
            Map<String, Object> changes = (Map<String, Object>) input.get("changes");


            // ----- 3. Find section safely -----
            Map<String, Object> section = configList.stream()
                    .filter(s -> sectionName.equals(s.get("section")))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Section not found: " + sectionName));

            // ----- 4. Get fields -----
            List<Map<String, Object>> fields = (List<Map<String, Object>>) section.get("fields");
            if (fields == null) {
                throw new RuntimeException("Fields list missing in section: " + sectionName);
            }

            // ----- 5. Update each changed field -----
            for (String fieldName : changes.keySet()) {

                // skip 'selectedValue' or others if they appear accidentally
                if (fieldName.equals("section")) continue;

                Object newValue = changes.get(fieldName);

                // find field by name
                Map<String, Object> field = fields.stream()
                        .filter(f -> fieldName.equals(f.get("name")))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException(
                                "Field '" + fieldName + "' not found in section '" + sectionName + "'"
                        ));

                // ----- validate option -----
                if (field.containsKey("options")) {
                    List<Object> options = (List<Object>) field.get("options");

                    if (!options.contains(newValue)) {
                        throw new RuntimeException(
                                "Invalid value '" + newValue + "' for field '" + fieldName +
                                        "'. Allowed: " + options
                        );
                    }
                }

                // ----- update selectedValue -----
                field.put("selectedValue", newValue);
            }

            // ----- 6. Save updated config back to file -----
            File file = new File(props.getFullPath());
            mapper.writeValue(file, configList);

        } catch (Exception e) {
            throw new RuntimeException("Error updating config: " + e.getMessage(), e);
        }
    }


    // UPDATE ONLY CHANGED FIELDS
/*
    public void updatePartialConfigIssue(List<Map<String, Object>> changesList) {
        try {
            String newValue = "";
            for(Map<String,Object> changes : changesList) {
                String sectionName = (String) changes.get("section");


                // ----- 1. Validate top-level JSON -----
//            if (!changes.containsKey("section") || !changes.containsKey("name")  || !changes.containsKey("selectedValue")) {
//                throw new IllegalArgumentException("JSON must contain 'section' and 'name' and 'selectedValue'");
//            }

                if (!changes.containsKey("section"))
                    throw new IllegalArgumentException("JSON missing 'section'");

                if (!changes.containsKey("fields"))
                    throw new IllegalArgumentException("JSON missing 'fields' array");


                // load array
                List<Map<String, Object>> configList = loadConfig();
                if (configList == null || configList.isEmpty()) {
                    throw new RuntimeException("Config file is empty or invalid");
                }

                List<Map<String, Object>> updatedFields =
                        (List<Map<String, Object>>) changes.get("fields");

                // ----- Validate fields array -----
                for (Map<String, Object> f : updatedFields) {
                    if (!f.containsKey("name"))
                        throw new IllegalArgumentException("Field object missing 'name'");
                    if (!f.containsKey("selectedValue"))
                        throw new IllegalArgumentException(
                                "Field '" + f.get("name") + "' missing 'selectedValue'"
                        );
                }


                // find section
                Map<String, Object> section = configList.stream()
                        .filter(s -> s.get("section").equals(sectionName))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Section not found: " + sectionName));

                // get fields array inside section
                List<Map<String, Object>> fields = (List<Map<String, Object>>) section.get("fields");

                if (fields == null) {
                    throw new RuntimeException("Fields list missing in section: " + sectionName);
                }


                // find section
                Map<String, Object> sectionChanged = changes.stream()
                        .filter(s -> s.get("section").equals(sectionName))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Section not found: " + sectionName));

                // get fields array inside section
                List<Map<String, Object>> fieldChanged = (List<Map<String, Object>>) sectionChanged.get("fields");

                if (fields == null) {
                    throw new RuntimeException("Fields list missing in section: " + sectionName);
                }

                // apply updates
                for (Map<String, Object> field : fieldChanged) {
                    String name = (String) field.get("name");
                    if (name == null || name.isEmpty())
                        throw new RuntimeException("Name is empty: " + name);


                    // find field by name
                    Map<String, Object> configFields = fields.stream()
                            .filter(f -> name.equals(f.get("name")))
                            .findFirst()
                            .orElseThrow(() -> new RuntimeException(
                                    "Field '" + name + "' not found in section '" + sectionName + "'"
                            ));

                    // ----- validate option -----
                    if (configFields.containsKey("options")) {
                        List<Object> options = (List<Object>) field.get("options");

                        if (field.get("selectedValue") != null)
                            newValue = field.get("selectedValue").toString();

                    */
/*if(newValue == null)
                    {
                        if (!options.contains(configFields.get("defaultValue"))) {
                            throw new RuntimeException(
                                    "Invalid value '" + newValue + "' for field '" + name +
                                            "'. Allowed: " + options
                            );
                        }
                    }
                        *//*
*/
/*throw new RuntimeException(
                                "Selected value Required");*//*
*/
/*
                    else{*//*

                        if (newValue != null && newValue.isEmpty() && newValue.trim().length() > 0) {
                            if (!options.contains(newValue)) {
                                throw new RuntimeException(
                                        "Invalid value '" + newValue + "' for field '" + name +
                                                "'. Allowed: " + options
                                );
                            }
                        }
                    }
//                }


                    if (changes.containsValue(name)) {

                        if (changes.get("selectedValue") == null || changes.get("selectedValue").toString().isEmpty())
                            throw new RuntimeException("selectedValue is empty: " + name);

                        if (changes.get("selectedValue") == null)
                            field.put("selectedValue", changes.get("defaultValue")); // always update selectedValue
                        else
                            field.put("selectedValue", changes.get("selectedValue")); // always update selectedValue
                    }
                }



            }

            // save back
            File file = new File(props.getFullPath());
            mapper.writeValue(file, changesList);

        } catch (Exception e) {
            throw new RuntimeException("Error updating config: " + e.getMessage(), e);
        }
    }
*/


    public void updatePartialConfig(List<Map<String, Object>> changesList) {
        try {
            // Load existing config file
            List<Map<String, Object>> configList = loadConfig();
            if (configList == null || configList.isEmpty()) {
                throw new RuntimeException("Config file is empty or invalid");
            }

            // Process each section from incoming JSON
            for (Map<String, Object> changeSection : changesList) {

                String sectionName = (String) changeSection.get("section");
                if (sectionName == null) {
                    throw new IllegalArgumentException("JSON missing 'section'");
                }

                List<Map<String, Object>> changedFields =
                        (List<Map<String, Object>>) changeSection.get("fields");

                if (changedFields == null) {
                    throw new IllegalArgumentException("JSON missing 'fields' array");
                }

                // Find the matching section in existing config
                Map<String, Object> existingSection = configList.stream()
                        .filter(s -> sectionName.equals(s.get("section")))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Section not found: " + sectionName));

                List<Map<String, Object>> existingFields =
                        (List<Map<String, Object>>) existingSection.get("fields");

                // Update each field
                for (Map<String, Object> changedField : changedFields) {

                    String name = (String) changedField.get("name");
                    Object newValue = changedField.get("selectedValue");

                    if (name == null) {
                        throw new RuntimeException("Field missing 'name'");
                    }

                    // Find the matching field in config
                    Map<String, Object> existingField = existingFields.stream()
                            .filter(f -> name.equals(f.get("name")))
                            .findFirst()
                            .orElseThrow(() -> new RuntimeException(
                                    "Field '" + name + "' not found in section '" + sectionName + "'"
                            ));

                    // Validate options if present
                    if (existingField.containsKey("options")) {
                        List<Object> allowedOptions =
                                (List<Object>) existingField.get("options");

                        if (newValue != null && !allowedOptions.contains(newValue)) {
                            throw new RuntimeException(
                                    "Invalid value '" + newValue + "' for field '" + name +
                                            "'. Allowed: " + allowedOptions
                            );
                        }
                    }

                    // Apply update
                    existingField.put("selectedValue",
                            newValue != null ? newValue : existingField.get("defaultValue"));
                }
            }

            // Save updated config
            File file = new File(props.getFullPath());
            mapper.writeValue(file, configList);

        } catch (Exception e) {
            throw new RuntimeException("Error updating config: " + e.getMessage(), e);
        }
    }

}
