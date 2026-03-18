package org.example.geminiaidemo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ValidationResult {

    private boolean      valid;
    private List<String> errors;
    private List<String> warnings;

    public ValidationResult() {
        this.errors   = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.valid    = true;
    }

    public void addError(String message)   { this.errors.add(message); this.valid = false; }
    public void addWarning(String message) { this.warnings.add(message); }

    public boolean      isValid()                  { return valid; }
    public void         setValid(boolean v)         { this.valid = v; }
    public List<String> getErrors()                { return errors; }
    public void         setErrors(List<String> v)  { this.errors = v; }
    public List<String> getWarnings()              { return warnings; }
    public void         setWarnings(List<String> v){ this.warnings = v; }
}