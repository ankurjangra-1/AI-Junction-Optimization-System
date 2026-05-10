export default function MetricCard({ title, value, subtitle, accent = "glow" }) {
  const accentClasses = {
    glow: "from-glow/30 to-transparent",
    emerald: "from-emerald/30 to-transparent",
    ember: "from-ember/30 to-transparent",
    danger: "from-danger/30 to-transparent",
    warning: "from-warning/30 to-transparent",
  };

  return (
    <div className="glass-panel group relative overflow-hidden rounded-3xl p-5 transition duration-300 hover:-translate-y-1">
      <div className={`absolute inset-0 bg-gradient-to-br ${accentClasses[accent] || accentClasses.glow} opacity-80`} />
      <div className="relative">
        <p className="text-sm uppercase tracking-[0.28em] text-mist">{title}</p>
        <p className="mt-4 text-3xl font-semibold text-white">{value}</p>
        <p className="mt-2 text-sm text-mist">{subtitle}</p>
      </div>
    </div>
  );
}
