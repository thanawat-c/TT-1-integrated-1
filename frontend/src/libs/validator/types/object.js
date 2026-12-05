export default class ObjectValidator {
  constructor(schema, message = "This field must be an object") {
    this.rules = [];

    this.rules.push({
      id: "object",
      rule: (v) => typeof v === "object" || v === null || v === undefined,
      message: message,
    });

    this.schema = schema;
  }

  required(message = "This field is required") {
    this.rules.push({
      id: "required",
      rule: (v) =>  v !== null && v !== undefined && Object.keys(v).length > 0,
      message: message,
    });
    return this;
  }

  validate(values) {
    const errors = {};
    for (const key of Object.keys(values)) {
      const validator = this.schema[key];
      if (!validator) continue;

      const error = validator.validate(values[key]);
      const isObjectValidator = validator instanceof ObjectValidator;
      const hasErrors = isObjectValidator ? Object.keys(error).length > 0 : error;

      if (hasErrors) {
        errors[key] = error;
      }
    }

    return errors;
  }

  getField(name) {
    return this.schema[name];
  }

  isRequired() {
    return this.rules.some(v => v.id === "required");
  }
}

