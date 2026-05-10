import { NavLink, Outlet } from "react-router-dom";
import { useTraffic } from "../context/TrafficContext";

const links = [
  { to: "/dashboard", label: "Dashboard" },
  { to: "/analytics", label: "Analytics" },
  { to: "/emergency", label: "Emergency Monitoring" },
  { to: "/predictions", label: "AI Predictions" },
];

export default function AppShell() {
  const { isSocketConnected, refreshOverview, runScenario, error } = useTraffic();

  return (
    <div className="min-h-screen bg-ink text-white">
      <div className="pointer-events-none fixed inset-0 overflow-hidden">
        <div className="orb orb-a" />
        <div className="orb orb-b" />
        <div className="orb orb-c" />
      </div>

      <div className="relative mx-auto flex min-h-screen max-w-7xl flex-col px-4 py-6 sm:px-6 lg:px-8">
        <header className="glass-panel mb-6 flex flex-col gap-4 rounded-3xl p-5 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <p className="text-xs uppercase tracking-[0.35em] text-glow">Smart Mobility Control Room</p>
            <h1 className="mt-2 text-3xl font-semibold tracking-tight text-white">AI Based Junction Optimization System</h1>
            <p className="mt-2 max-w-2xl text-sm text-mist">
              Real-time signal optimization, emergency green-corridor handling, AI predictions, and congestion analytics for a
              live four-way intersection.
            </p>
          </div>

          <div className="flex flex-col gap-3 lg:items-end">
            <div className="flex flex-wrap items-center gap-3">
              <span
                className={`rounded-full border px-3 py-1 text-xs font-medium ${
                  isSocketConnected
                    ? "border-emerald/50 bg-emerald/15 text-emerald"
                    : "border-danger/50 bg-danger/15 text-danger"
                }`}
              >
                {isSocketConnected ? "Realtime stream connected" : "Realtime stream reconnecting"}
              </span>
              <button
                type="button"
                onClick={refreshOverview}
                className="rounded-full border border-white/10 bg-white/5 px-4 py-2 text-sm text-white transition hover:bg-white/10"
              >
                Refresh Overview
              </button>
              <button
                type="button"
                onClick={() => runScenario("AMBULANCE_PRIORITY")}
                className="rounded-full bg-gradient-to-r from-danger to-ember px-4 py-2 text-sm font-medium text-white shadow-neon transition hover:scale-[1.02]"
              >
                Trigger Emergency
              </button>
            </div>
            {error ? <p className="max-w-md text-right text-sm text-danger">{error}</p> : null}
          </div>
        </header>

        <div className="mb-6 flex flex-wrap gap-3">
          {links.map((link) => (
            <NavLink
              key={link.to}
              to={link.to}
              className={({ isActive }) =>
                `rounded-full border px-4 py-2 text-sm transition ${
                  isActive
                    ? "border-glow/60 bg-glow/10 text-white shadow-neon"
                    : "border-white/10 bg-white/5 text-mist hover:border-white/20 hover:text-white"
                }`
              }
            >
              {link.label}
            </NavLink>
          ))}
        </div>

        <main className="flex-1">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
