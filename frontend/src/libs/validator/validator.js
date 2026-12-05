import StringValidator from "./types/string";
import NumberValidator from "./types/number";
import ObjectValidator from "./types/object";
import BooleanValidator from "./types/boolean";

export const v = {
  object: (schema, message = "This field must be an object") =>
    new ObjectValidator(schema, message),
  string: (message = "This field must be a string") =>
    new StringValidator(message),
  number: (message = "This field must be a number") =>
    new NumberValidator(message),
  boolean: (message = "This field must be a boolean") =>       
    new BooleanValidator(message),
};
