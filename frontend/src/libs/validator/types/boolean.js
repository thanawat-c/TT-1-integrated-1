export default class BooleanValidator {
  constructor(message = "This field must be a boolean") {
    this.rules = [];

    this.rules.push({
      id: "boolean",
      rule: (v) => typeof v === "boolean",
      message: message,
    });
  }

  required(message = "This field is required") {
    this.rules.push({
      id: "required",
      rule: (v) => v !== null && v !== undefined,
      message: message,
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
    return this.rules.some((v) => v.id === "required");
  }
}