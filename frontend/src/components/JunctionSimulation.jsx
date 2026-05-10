const directions = ["north", "east", "south", "west"];

function lampClass(active, emergency) {
  if (emergency) {
    return "bg-danger shadow-[0_0_20px_rgba(255,93,115,0.6)]";
  }
  return active ? "bg-emerald shadow-[0_0_20px_rgba(62,233,141,0.6)]" : "bg-warning/70";
}

export default function JunctionSimulation({ snapshot }) {
  const signalPlan = snapshot?.signalPlan;
  const activeDirection = signalPlan?.greenDirection?.toLowerCase();
  const loads = snapshot?.directionLoad || {};

  return (
    <section className="glass-panel rounded-[2rem] p-6">
      <div className="mb-6 flex items-center justify-between">
        <div>
          <p className="text-sm uppercase tracking-[0.32em] text-mist">Junction Simulation</p>
          <h3 className="mt-2 text-xl font-semibold text-white">Live adaptive four-way intersection</h3>
        </div>
        <div className="rounded-full border border-white/10 bg-white/5 px-3 py-1 text-sm text-mist">
          {signalPlan?.mode || "Awaiting signal plan"}
        </div>
      </div>

      <div className="grid gap-6 lg:grid-cols-[1.2fr_0.8fr]">
        <div className="junction-grid">
          <div className="road road-vertical" />
          <div className="road road-horizontal" />
          <div className="intersection-core" />

          {directions.map((direction) => (
            <div key={direction} className={`direction-card direction-${direction}`}>
              <div className="flex items-center justify-between">
                <span className="text-xs uppercase tracking-[0.3em] text-mist">{direction}</span>
                <span className={`signal-lamp ${lampClass(activeDirection === direction, signalPlan?.greenCorridorActive)}`} />
              </div>
              <p className="mt-4 text-3xl font-semibold text-white">{loads[direction] ?? 0}</p>
              <p className="mt-1 text-sm text-mist">Queued vehicles</p>
            </div>
          ))}
        </div>

        <div className="space-y-4">
          <div className="rounded-3xl border border-white/10 bg-white/5 p-4">
            <p className="text-sm uppercase tracking-[0.25em] text-mist">Cycle allocation</p>
            <div className="mt-4 space-y-3">
              {directions.map((direction) => (
                <div key={direction}>
                  <div className="mb-1 flex items-center justify-between text-sm text-mist">
                    <span>{direction.toUpperCase()}</span>
                    <span>{signalPlan?.[`${direction}Seconds`] ?? 0}s</span>
                  </div>
                  <div className="h-2 rounded-full bg-white/10">
                    <div
                      className="h-2 rounded-full bg-gradient-to-r from-glow to-emerald"
                      style={{
                        width: `${Math.min(
                          100,
                          ((signalPlan?.[`${direction}Seconds`] ?? 0) / Math.max(signalPlan?.cycleLengthSeconds || 1, 1)) * 100
                        )}%`,
                      }}
                    />
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="rounded-3xl border border-white/10 bg-white/5 p-4">
            <p className="text-sm uppercase tracking-[0.25em] text-mist">Optimization reasoning</p>
            <p className="mt-3 text-sm leading-6 text-white/90">{signalPlan?.reasoning || "Waiting for live optimization feedback."}</p>
          </div>
        </div>
      </div>
    </section>
  );
}
