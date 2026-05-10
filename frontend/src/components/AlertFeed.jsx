import { formatTimestamp } from "../utils/format";

export default function AlertFeed({ snapshot }) {
  const alerts = snapshot?.alerts || [];

  return (
    <section className="glass-panel rounded-[2rem] p-6">
      <div className="mb-5 flex items-center justify-between">
        <div>
          <p className="text-sm uppercase tracking-[0.32em] text-mist">Alert Feed</p>
          <h3 className="mt-2 text-xl font-semibold text-white">Operational notifications</h3>
        </div>
        <span className="rounded-full border border-white/10 bg-white/5 px-3 py-1 text-sm text-mist">
          {formatTimestamp(snapshot?.timestamp)}
        </span>
      </div>

      <div className="space-y-3">
        {alerts.map((alert) => (
          <div key={alert} className="rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-white/90">
            {alert}
          </div>
        ))}
      </div>
    </section>
  );
}
