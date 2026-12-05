const formatPrice = (price) => {
  if (price == null) return "-";
  return Number(price).toLocaleString("th-TH");
};

const displayOrDash = (val) => {
  return val == null ? "-" : val;
};

export const formatter = {
  price: formatPrice,
  displayOrDash,
};
