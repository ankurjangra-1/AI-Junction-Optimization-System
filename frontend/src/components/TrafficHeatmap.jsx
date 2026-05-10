const cells = [
  { key: "north", label: "North" },
  { key: "east", label: "East" },
  { key: "south", label: "South" },
  { key: "west", label: "West" },
];

function intensityClass(value) {
  if (value >= 24) return "from-danger/60 to-danger/25";
  if (value >= 16) return "from-warning/60 to-warning/20";
  if (value >= 8) return "from-glow/60 to-glow/20";
  return "from-emerald/50 to-emerald/15";
}

export default function TrafficHeatmap({ directionLoad }) {
  return (
    <section className="glass-panel rounded-[2rem] p-6">
      <div className="mb-6">
        <p className="text-sm uppercase tracking-[0.32em] text-mist">Traffic Heatmap</p>
        <h3 className="mt-2 text-xl font-semibold text-white">Queue pressure by approach</h3>
      </div>

      <div className="grid grid-cols-2 gap-4">
        {cells.map((cell) => {
          const value = directionLoad?.[cell.key] ?? 0;
          return (
            <div
              key={cell.key}
              className={`rounded-3xl border border-white/10 bg-gradient-to-br ${intensityClass(value)} p-5 transition hover:-translate-y-1`}
            >
              <p className="text-xs uppercase tracking-[0.3em] text-white/70">{cell.label}</p>
              <p className="mt-3 text-3xl font-semibold text-white">{value}</p>
              <p className="mt-1 text-sm text-white/80">{value >= 20 ? "Heavy backlog" : value >= 10 ? "Moderate load" : "Stable flow"}</p>
            </div>
          );
        })}
      </div>
    </section>
  );
}
