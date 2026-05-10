import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
  Area,
  AreaChart,
} from "recharts";
import AlertFeed from "../components/AlertFeed";
import JunctionSimulation from "../components/JunctionSimulation";
import MetricCard from "../components/MetricCard";
import TrafficHeatmap from "../components/TrafficHeatmap";
import { useTraffic } from "../context/TrafficContext";
import { formatNumber, formatPercent, formatTimestamp } from "../utils/format";

const scenarios = [
  { label: "Normal Flow", value: "NORMAL_FLOW" },
  { label: "Rush Hour", value: "RUSH_HOUR" },
  { label: "Evening Peak", value: "EVENING_PEAK" },
  { label: "Violation Sweep", value: "VIOLATION_SWEEP" },
];

export default function DashboardPage() {
  const { overview, loading, runScenario } = useTraffic();
  const snapshot = overview?.currentSnapshot;
  const history = overview?.recentHistory || [];
  const vehicleMix = snapshot?.vehicleCounts
    ? [
        { name: "Car", value: snapshot.vehicleCounts.car },
        { name: "Truck", value: snapshot.vehicleCounts.truck },
        { name: "Bike", value: snapshot.vehicleCounts.bike },
        { name: "Bus", value: snapshot.vehicleCounts.bus },
        { name: "Ambulance", value: snapshot.vehicleCounts.ambulance },
      ]
    : [];

  return (
    <div className="space-y-6">
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <MetricCard
          title="Total Vehicles"
          value={loading ? "Loading..." : formatNumber(snapshot?.vehicleCounts?.total)}
          subtitle={`Live feed updated at ${formatTimestamp(snapshot?.timestamp)}`}
        />
        <MetricCard
          title="Density Score"
          value={loading ? "Loading..." : formatNumber(snapshot?.densityScore, 1)}
          subtitle={`Congestion level: ${snapshot?.congestionLevel || "N/A"}`}
          accent="warning"
        />
        <MetricCard
          title="Average Wait"
          value={loading ? "Loading..." : `${formatNumber(snapshot?.analytics?.averageWaitSeconds, 1)} sec`}
          subtitle={`Wait reduction: ${formatPercent(snapshot?.analytics?.estimatedWaitReductionPercent || 0)}`}
          accent="emerald"
        />
        <MetricCard
          title="Signal Mode"
          value={snapshot?.signalPlan?.mode || "Adaptive"}
          subtitle={`Green direction: ${snapshot?.signalPlan?.greenDirection || "Pending"}`}
          accent={snapshot?.signalPlan?.greenCorridorActive ? "danger" : "ember"}
        />
      </div>

      <div className="glass-panel rounded-[2rem] p-6">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <div>
            <p className="text-sm uppercase tracking-[0.32em] text-mist">Scenario Lab</p>
            <h3 className="mt-2 text-xl font-semibold text-white">Drive the simulation</h3>
          </div>
          <div className="flex flex-wrap gap-3">
            {scenarios.map((scenario) => (
              <button
                key={scenario.value}
                type="button"
                onClick={() => runScenario(scenario.value)}
                className="rounded-full border border-white/10 bg-white/5 px-4 py-2 text-sm text-white transition hover:border-glow/50 hover:bg-white/10"
              >
                {scenario.label}
              </button>
            ))}
          </div>
        </div>
      </div>

      <div className="grid gap-6 xl:grid-cols-[1.2fr_0.8fr]">
        <JunctionSimulation snapshot={snapshot} />
        <TrafficHeatmap directionLoad={snapshot?.directionLoad} />
      </div>

      <div className="grid gap-6 xl:grid-cols-[1.15fr_0.85fr]">
        <section className="glass-panel rounded-[2rem] p-6">
          <div className="mb-6">
            <p className="text-sm uppercase tracking-[0.32em] text-mist">Live Trends</p>
            <h3 className="mt-2 text-xl font-semibold text-white">Density and waiting time</h3>
          </div>
          <div className="h-80">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={history}>
                <defs>
                  <linearGradient id="densityGradient" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#37d4ff" stopOpacity={0.6} />
                    <stop offset="95%" stopColor="#37d4ff" stopOpacity={0} />
                  </linearGradient>
                  <linearGradient id="waitGradient" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#ff8d5c" stopOpacity={0.6} />
                    <stop offset="95%" stopColor="#ff8d5c" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid stroke="rgba(255,255,255,0.08)" vertical={false} />
                <XAxis dataKey="timestamp" tickFormatter={formatTimestamp} stroke="#9db4d1" />
                <YAxis stroke="#9db4d1" />
                <Tooltip
                  formatter={(value) => formatNumber(value, 1)}
                  labelFormatter={formatTimestamp}
                  contentStyle={{ background: "#0e182a", border: "1px solid rgba(255,255,255,0.08)", borderRadius: 16 }}
                />
                <Area type="monotone" dataKey="densityScore" stroke="#37d4ff" fill="url(#densityGradient)" strokeWidth={3} />
                <Area type="monotone" dataKey="averageWaitSeconds" stroke="#ff8d5c" fill="url(#waitGradient)" strokeWidth={3} />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </section>

        <section className="glass-panel rounded-[2rem] p-6">
          <div className="mb-6">
            <p className="text-sm uppercase tracking-[0.32em] text-mist">Vehicle Detection</p>
            <h3 className="mt-2 text-xl font-semibold text-white">YOLO class distribution</h3>
          </div>
          <div className="h-80">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={vehicleMix}>
                <CartesianGrid stroke="rgba(255,255,255,0.08)" vertical={false} />
                <XAxis dataKey="name" stroke="#9db4d1" />
                <YAxis stroke="#9db4d1" />
                <Tooltip
                  formatter={(value) => formatNumber(value)}
                  contentStyle={{ background: "#0e182a", border: "1px solid rgba(255,255,255,0.08)", borderRadius: 16 }}
                />
                <Bar dataKey="value" fill="#3ee98d" radius={[10, 10, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </section>
      </div>

      <AlertFeed snapshot={snapshot} />
    </div>
  );
}
