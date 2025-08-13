package com.gradlemedium204.notification.dto;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Data transfer object for template rendering requests containing template identifier and variable values.
 * This class is used to pass information needed to render a notification template with specific
 * variable substitutions, locale preferences, and output format.
 */
public class TemplateRenderRequest {

    /**
     * Unique identifier of the template to render.
     */
    private String templateId;

    /**
     * Variables to substitute in the template.
     * Keys represent variable names, values represent the substitution values.
     */
    private Map<String, Object> variables;

    /**
     * Locale for template rendering, affecting language and formatting.
     */
    private String locale;

    /**
     * Desired output format (HTML, plain text, etc.)
     */
    private String outputFormat;

    /**
     * Default constructor.
     */
    public TemplateRenderRequest() {
        this.variables = new HashMap<>();
    }

    /**
     * Constructor with template ID.
     *
     * @param templateId the template identifier
     */
    public TemplateRenderRequest(String templateId) {
        this.templateId = templateId;
        this.variables = new HashMap<>();
    }

    /**
     * Full constructor.
     *
     * @param templateId   the template identifier
     * @param variables    the variables for template substitution
     * @param locale       the locale for rendering
     * @param outputFormat the desired output format
     */
    public TemplateRenderRequest(String templateId, Map<String, Object> variables, String locale, String outputFormat) {
        this.templateId = templateId;
        this.variables = variables != null ? new HashMap<>(variables) : new HashMap<>();
        this.locale = locale;
        this.outputFormat = outputFormat;
    }

    /**
     * Checks if a specific variable is present in the request.
     *
     * @param variableName the name of the variable to check
     * @return true if the variable exists, false otherwise
     */
    public boolean hasVariable(String variableName) {
        if (variableName == null || variables == null) {
            return false;
        }
        return variables.containsKey(variableName);
    }

    /**
     * Gets the value of a specific variable.
     *
     * @param variableName the name of the variable to retrieve
     * @return the variable value, or null if the variable doesn't exist
     */
    public Object getVariableValue(String variableName) {
        if (variableName == null || variables == null) {
            return null;
        }
        return variables.get(variableName);
    }

    /**
     * Adds a new variable to the template variables.
     *
     * @param variableName  the name of the variable
     * @param variableValue the value of the variable
     * @return this instance for method chaining
     */
    public TemplateRenderRequest addVariable(String variableName, Object variableValue) {
        if (this.variables == null) {
            this.variables = new HashMap<>();
        }
        this.variables.put(variableName, variableValue);
        return this;
    }

    /**
     * @return the template identifier
     */
    public String getTemplateId() {
        return templateId;
    }

    /**
     * @param templateId the template identifier to set
     */
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    /**
     * @return an unmodifiable view of the variables map
     */
    public Map<String, Object> getVariables() {
        return variables != null ? Collections.unmodifiableMap(variables) : Collections.emptyMap();
    }

    /**
     * @param variables the variables map to set
     */
    public void setVariables(Map<String, Object> variables) {
        this.variables = variables != null ? new HashMap<>(variables) : new HashMap<>();
    }

    /**
     * @return the locale for template rendering
     */
    public String getLocale() {
        return locale;
    }

    /**
     * @param locale the locale to set
     */
    public void setLocale(String locale) {
        this.locale = locale;
    }

    /**
     * @return the desired output format
     */
    public String getOutputFormat() {
        return outputFormat;
    }

    /**
     * @param outputFormat the output format to set
     */
    public void setOutputFormat(String outputFormat) {
        this.outputFormat = outputFormat;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        TemplateRenderRequest that = (TemplateRenderRequest) o;
        
        return Objects.equals(templateId, that.templateId) &&
               Objects.equals(variables, that.variables) &&
               Objects.equals(locale, that.locale) &&
               Objects.equals(outputFormat, that.outputFormat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(templateId, variables, locale, outputFormat);
    }

    @Override
    public String toString() {
        return "TemplateRenderRequest{" +
                "templateId='" + templateId + '\'' +
                ", variables=" + variables +
                ", locale='" + locale + '\'' +
                ", outputFormat='" + outputFormat + '\'' +
                '}';
    }
}