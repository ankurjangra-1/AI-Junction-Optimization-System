import MetricCard from "../components/MetricCard";
import { useTraffic } from "../context/TrafficContext";
import { formatNumber, formatTimestamp } from "../utils/format";

export default function EmergencyMonitoringPage() {
  const { overview } = useTraffic();
  const snapshot = overview?.currentSnapshot;
  const emergencyHistory = overview?.emergencyHistory || [];
  const emergency = snapshot?.emergency;
  const signalPlan = snapshot?.signalPlan;

  return (
    <div className="space-y-6">
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <MetricCard
          title="Emergency Active"
          value={emergency?.active ? "YES" : "NO"}
          subtitle={emergency?.details || "No emergency vehicle in the current frame"}
          accent={emergency?.active ? "danger" : "emerald"}
        />
        <MetricCard
          title="Priority Direction"
          value={signalPlan?.greenDirection || "N/A"}
          subtitle="Approach receiving the primary green phase"
          accent="glow"
        />
        <MetricCard
          title="Cycle Length"
          value={`${formatNumber(signalPlan?.cycleLengthSeconds || 0)} sec`}
          subtitle={`Mode: ${signalPlan?.mode || "Adaptive"}`}
          accent="warning"
        />
        <MetricCard
          title="Priority Score"
          value={formatNumber(emergency?.priorityScore || 0, 1)}
          subtitle="Higher score indicates stronger emergency routing priority"
          accent="ember"
        />
      </div>

      <section className="glass-panel rounded-[2rem] p-6">
        <div className="mb-6">
          <p className="text-sm uppercase tracking-[0.32em] text-mist">Green Corridor Status</p>
          <h3 className="mt-2 text-xl font-semibold text-white">Current emergency response plan</h3>
        </div>
        <div className="grid gap-4 lg:grid-cols-2">
          <div className="rounded-3xl border border-white/10 bg-danger/10 p-5">
            <p className="text-sm uppercase tracking-[0.28em] text-danger">Emergency Signal Logic</p>
            <p className="mt-3 text-lg font-semibold text-white">{signalPlan?.reasoning || "Awaiting signal optimization details."}</p>
            <p className="mt-2 text-sm text-white/80">
              Green corridor active: {signalPlan?.greenCorridorActive ? "Yes" : "No"}
            </p>
          </div>
          <div className="rounded-3xl border border-white/10 bg-white/5 p-5">
            <p className="text-sm uppercase tracking-[0.28em] text-mist">Latest emergency snapshot</p>
            <p className="mt-3 text-lg font-semibold text-white">{emergency?.type || "No active emergency"}</p>
            <p className="mt-2 text-sm text-white/80">Detected at: {formatTimestamp(emergency?.detectedAt || snapshot?.timestamp)}</p>
            <p className="mt-2 text-sm text-white/80">Direction: {emergency?.direction || "N/A"}</p>
          </div>
        </div>
      </section>

      <section className="glass-panel rounded-[2rem] p-6">
        <div className="mb-6">
          <p className="text-sm uppercase tracking-[0.32em] text-mist">Emergency History</p>
          <h3 className="mt-2 text-xl font-semibold text-white">Recent response log</h3>
        </div>
        <div className="space-y-3">
          {emergencyHistory.map((item, index) => (
            <div key={`${item.detectedAt}-${index}`} className="rounded-3xl border border-white/10 bg-white/5 p-4">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <p className="text-sm font-medium text-white">{item.type}</p>
                  <p className="mt-1 text-sm text-mist">{item.details}</p>
                </div>
                <div className="text-right text-sm text-mist">
                  <p>{item.direction || "N/A"}</p>
                  <p>{formatTimestamp(item.detectedAt)}</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
