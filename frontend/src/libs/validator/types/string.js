export default class StringValidator {
  constructor(message = "This field must be a string") {
    this.rules = [];

    this.rules.push({
      id: "string",
      rule: (v) => typeof v === "string" || v === null || v === undefined,
      message: message,
    });
  }

  required(message = "*") {
    this.rules.push({
      id: "required",
      rule: (v) => v !== null && v !== undefined,
      message: message,
    });
    return this;
  }

  nonEmpty(message = "This field is non empty") {
    this.rules.push({
      id: "nonEmpty",
      rule: (v) => typeof v === "string" && v.trim() !== "",
      message: message,
    });
    return this;
  }

  minLength(min, message = "This field must be at least " + min + " characters long") {
    this.rules.push({
      id: "minLength",
      rule: (v) =>  v === null || v === undefined ? true : (v.trim().length >= min),
      message: message,
    });
    return this;
  }

  maxLength(max, message = "This field must be at most " + max + " characters long") {
    this.rules.push({
      id: "maxLength",
      rule: (v) =>  v === null || v === undefined ? true :  v.trim().length <= max ,
      message: message,
    });
    return this;
  }

  url(message = "This field must be a valid URL") {
    this.rules.push({
      id: "url",
      rule: (v) => {
        if (typeof v !== "string") return true; 
        
        try {
          new URL(v);
          return true;
        } catch {
          return false;
        }
      },
      message: message,
    });
    return this;
  }

  optional() {
    this.rules.push({
      id: "optional",
      rule: (v) => v === null || v === undefined || typeof v === "number",
      message: null,  
    });
    return this;
  }

  validate(value) {
    for (const rule of this.rules) {
      if (!rule.rule(value)) {
        return rule.message;
      }
    }
    return null;
  }

  isRequired() {
    return this.rules.some(v => v.id === "required");
  }

  isNonEmpty() {
    return this.rules.some(v => v.id === "nonEmpty");
  }

  email(message = "This field must be a valid email") {
    this.rules.push({
      id: "email",
      rule: (v) => {
        if (v === null || v === undefined) return true;
        if (typeof v !== "string") return false;
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(v.trim());
      },
      message: message,
    });
    return this;
  }

  pattern(regex, message = "This field format is invalid") {
    this.rules.push({
      id: "pattern",
      rule: (v) => {
        if (v === null || v === undefined) return true;
        if (typeof v !== "string") return false;
        return regex.test(v);
      },
      message: message,
    });
    return this;
  }
}
