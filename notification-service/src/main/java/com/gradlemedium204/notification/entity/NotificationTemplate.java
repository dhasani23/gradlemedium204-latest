package com.gradlemedium204.notification.entity;

import com.gradlemedium204.notification.enums.NotificationChannel;
import com.gradlemedium204.notification.enums.TemplateType;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Entity representing notification templates with content, variables, and formatting information 
 * for different channels. Templates are used to generate consistent notification content
 * with variable substitution capabilities.
 *
 * @since 1.0
 */
@Entity
@Table(name = "notification_templates", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"template_id", "version"}))
public class NotificationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique template identifier used for lookup and reference
     */
    @Column(name = "template_id", nullable = false, length = 100)
    private String templateId;

    /**
     * Human-readable template name for display purposes
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Template description for administrators
     */
    @Column(name = "description", length = 500)
    private String description;

    /**
     * Target notification channel for this template
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private NotificationChannel channel;

    /**
     * Template content type (e.g., HTML, PLAIN_TEXT)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "template_type", nullable = false)
    private TemplateType templateType;

    /**
     * Template subject with placeholders for variables
     */
    @Column(name = "subject", length = 255)
    private String subject;

    /**
     * Template content with placeholders for variables
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * JSON string of available variables with their descriptions and validation rules
     */
    @Column(name = "variables", columnDefinition = "TEXT")
    private String variables;

    /**
     * Flag indicating if the template is active and available for use
     */
    @Column(name = "is_active")
    private boolean isActive = true;

    /**
     * Template version number for managing updates
     */
    @Column(name = "version", nullable = false)
    private Integer version = 1;

    /**
     * Template creation timestamp
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Template last update timestamp
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Regular expression pattern to find template variables in the format ${variable_name}
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\$\\{([^}]+)\\}");

    /**
     * Default constructor required by JPA
     */
    public NotificationTemplate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Render the template with the provided variables, replacing placeholders with actual values
     *
     * @param variables Map of variable names and their values for substitution
     * @return The rendered template with variables replaced
     * @throws IllegalArgumentException if required variables are missing
     */
    public String render(Map<String, Object> variables) {
        if (!validateVariables(variables)) {
            throw new IllegalArgumentException("Missing required variables for template: " + templateId);
        }

        String rendered = content;
        Matcher matcher = VARIABLE_PATTERN.matcher(rendered);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String variableName = matcher.group(1);
            Object value = variables.get(variableName);
            String replacement = (value != null) ? value.toString() : "";
            
            // Escape any '$' and '\' in the replacement string for appendReplacement
            replacement = replacement.replace("\\", "\\\\").replace("$", "\\$");
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * Validate if all required variables are provided for template rendering
     *
     * @param variables Map of variable names and their values
     * @return true if all required variables are provided, false otherwise
     */
    public boolean validateVariables(Map<String, Object> variables) {
        if (variables == null) {
            return false;
        }

        try {
            // Parse the template's variables JSON string
            if (this.variables != null && !this.variables.trim().isEmpty()) {
                JSONObject templateVars = new JSONObject(this.variables);
                
                // Check for the "required" array if it exists
                if (templateVars.has("required")) {
                    JSONArray requiredVars = templateVars.getJSONArray("required");
                    
                    // Verify all required variables are present
                    for (int i = 0; i < requiredVars.length(); i++) {
                        String requiredVar = requiredVars.getString(i);
                        if (!variables.containsKey(requiredVar)) {
                            return false;
                        }
                    }
                }
            }
            
            // Also check for any variables referenced in the template content
            Matcher matcher = VARIABLE_PATTERN.matcher(content);
            while (matcher.find()) {
                String variableName = matcher.group(1);
                if (!variables.containsKey(variableName)) {
                    // FIXME: Consider if all referenced variables should be required
                    // Currently we only enforce variables explicitly marked as required in the JSON
                    // return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            // TODO: Add proper logging here
            return false;
        }
    }

    /**
     * Extract all variable names referenced in the template
     *
     * @return Map of variable names found in the template
     */
    public Map<String, Boolean> extractVariables() {
        Map<String, Boolean> extractedVars = new HashMap<>();
        Matcher matcher = VARIABLE_PATTERN.matcher(content);
        
        // Extract variables from content
        while (matcher.find()) {
            String varName = matcher.group(1);
            extractedVars.put(varName, false);
        }
        
        // Extract variables from subject if not null
        if (subject != null) {
            matcher = VARIABLE_PATTERN.matcher(subject);
            while (matcher.find()) {
                String varName = matcher.group(1);
                extractedVars.put(varName, false);
            }
        }
        
        // Mark required variables based on JSON definition
        try {
            if (variables != null && !variables.isEmpty()) {
                JSONObject templateVars = new JSONObject(variables);
                if (templateVars.has("required")) {
                    JSONArray requiredVars = templateVars.getJSONArray("required");
                    for (int i = 0; i < requiredVars.length(); i++) {
                        String requiredVar = requiredVars.getString(i);
                        extractedVars.put(requiredVar, true);
                    }
                }
            }
        } catch (Exception e) {
            // TODO: Add proper logging
        }
        
        return extractedVars;
    }

    /**
     * Verify that the template is compatible with its associated channel
     *
     * @return true if the template type is compatible with the channel, false otherwise
     */
    public boolean isValidForChannel() {
        return templateType.isCompatibleWith(channel);
    }

    /**
     * Create a new version of this template
     *
     * @return a new NotificationTemplate instance with incremented version
     */
    public NotificationTemplate createNewVersion() {
        NotificationTemplate newVersion = new NotificationTemplate();
        newVersion.templateId = this.templateId;
        newVersion.name = this.name;
        newVersion.description = this.description;
        newVersion.channel = this.channel;
        newVersion.templateType = this.templateType;
        newVersion.subject = this.subject;
        newVersion.content = this.content;
        newVersion.variables = this.variables;
        newVersion.isActive = this.isActive;
        newVersion.version = this.version + 1;
        newVersion.createdAt = LocalDateTime.now();
        newVersion.updatedAt = LocalDateTime.now();
        
        return newVersion;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public TemplateType getTemplateType() {
        return templateType;
    }

    public void setTemplateType(TemplateType templateType) {
        this.templateType = templateType;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getVariables() {
        return variables;
    }

    public void setVariables(String variables) {
        this.variables = variables;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        NotificationTemplate template = (NotificationTemplate) o;

        if (templateId != null ? !templateId.equals(template.templateId) : template.templateId != null) return false;
        return version != null ? version.equals(template.version) : template.version == null;
    }

    @Override
    public int hashCode() {
        int result = templateId != null ? templateId.hashCode() : 0;
        result = 31 * result + (version != null ? version.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "NotificationTemplate{" +
                "id=" + id +
                ", templateId='" + templateId + '\'' +
                ", name='" + name + '\'' +
                ", channel=" + channel +
                ", templateType=" + templateType +
                ", version=" + version +
                ", isActive=" + isActive +
                '}';
    }
}