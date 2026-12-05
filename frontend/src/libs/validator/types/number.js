export default class NumberValidator {
  constructor(message = "This field must be a number") {
    this.rules = [];

    this.rules.push({
      id: "number",
      rule: (v) => {
        if (v === null || v === undefined) return true;
        if (typeof v === "number") return true;
        if (typeof v === "string" && v.trim() !== "" && !isNaN(Number(v))) return true;
        return false;
      },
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

  min(min, message = "This field must be greater than or equal to " + min) {
    this.rules.push({
      id: "min",
      rule: (v) => v === null || v === undefined ? true : v >= min,
      message: message,
    });
    return this;
  }

  max(max, message = "This field must be less than or equal to " + max) {
    this.rules.push({
      id: "max",
      rule: (v) => v === null || v === undefined ? true : v <= max,
      message: message,
    });
    return this;
  }

  maxDecimalPlaces(maxDigits, message = `This field must have at most ${maxDigits} decimal places`) {
    this.rules.push({
      id: "maxDecimalPlaces",
      rule: (v) => {
        if(v === null || v === undefined ) return true;
        if (typeof v !== "number") return true;
        const decimalPart = v.toString().split(".")[1];
        return !decimalPart || decimalPart.length <= maxDigits;
      },
      message: message,
    });
    return this;
  }

  validate(value) {
    const numberRule = this.rules.find(rule => rule.id === "number");
    if (numberRule && !numberRule.rule(value)) {
      return numberRule.message;
    }
  
    for (const rule of this.rules) {
      if (rule.id === "number") continue;
      
      if (!rule.rule(value)) {
        return rule.message;
      }
    }
    return null;
  }

  isRequired() {
    return this.rules.some(v => v.id === "required");
  }
}