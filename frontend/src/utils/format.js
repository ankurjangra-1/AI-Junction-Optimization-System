export function formatNumber(value, fractionDigits = 0) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "--";
  }
  return Number(value).toLocaleString("en-IN", {
    maximumFractionDigits: fractionDigits,
    minimumFractionDigits: fractionDigits,
  });
}

export function formatPercent(value) {
  return `${formatNumber(value, 1)}%`;
}

export function formatTimestamp(value) {
  if (!value) {
    return "--";
  }
  return new Date(value).toLocaleTimeString("en-IN", {
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
}

export function levelTone(level) {
  switch ((level || "").toUpperCase()) {
    case "CRITICAL":
      return "text-danger";
    case "HIGH":
      return "text-warning";
    case "MEDIUM":
      return "text-emerald";
    default:
      return "text-glow";
  }
}
