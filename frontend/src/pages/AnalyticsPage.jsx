import { Bar, BarChart, CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import MetricCard from "../components/MetricCard";
import { useTraffic } from "../context/TrafficContext";
import { formatNumber, formatPercent, formatTimestamp } from "../utils/format";

export default function AnalyticsPage() {
  const { overview } = useTraffic();
  const snapshot = overview?.currentSnapshot;
  const history = overview?.recentHistory || [];

  return (
    <div className="space-y-6">
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <MetricCard
          title="Fuel Saved"
          value={`${formatNumber(snapshot?.analytics?.fuelSavedLitersPerHour, 2)} L/hr`}
          subtitle="Estimated reduction from adaptive cycle timing"
          accent="emerald"
        />
        <MetricCard
          title="CO2 Reduced"
          value={`${formatNumber(snapshot?.analytics?.co2ReducedKgPerHour, 2)} kg/hr`}
          subtitle="Emission savings from shorter idle time"
          accent="glow"
        />
        <MetricCard
          title="Throughput Gain"
          value={formatPercent(snapshot?.analytics?.throughputGainPercent || 0)}
          subtitle="Projected improvement against fixed-timer baseline"
          accent="warning"
        />
        <MetricCard
          title="Congestion Score"
          value={formatNumber(snapshot?.analytics?.congestionScore, 1)}
          subtitle="Weighted score using delay, queues, and density"
          accent="ember"
        />
      </div>

      <div className="grid gap-6 xl:grid-cols-[1.1fr_0.9fr]">
        <section className="glass-panel rounded-[2rem] p-6">
          <div className="mb-6">
            <p className="text-sm uppercase tracking-[0.32em] text-mist">Performance Curve</p>
            <h3 className="mt-2 text-xl font-semibold text-white">Vehicle load versus wait time</h3>
          </div>
          <div className="h-80">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={history}>
                <CartesianGrid stroke="rgba(255,255,255,0.08)" vertical={false} />
                <XAxis dataKey="timestamp" tickFormatter={formatTimestamp} stroke="#9db4d1" />
                <YAxis stroke="#9db4d1" />
                <Tooltip
                  formatter={(value) => formatNumber(value, 1)}
                  labelFormatter={formatTimestamp}
                  contentStyle={{ background: "#0e182a", border: "1px solid rgba(255,255,255,0.08)", borderRadius: 16 }}
                />
                <Line type="monotone" dataKey="totalVehicles" stroke="#37d4ff" strokeWidth={3} dot={false} />
                <Line type="monotone" dataKey="averageWaitSeconds" stroke="#ff8d5c" strokeWidth={3} dot={false} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </section>

        <section className="glass-panel rounded-[2rem] p-6">
          <div className="mb-6">
            <p className="text-sm uppercase tracking-[0.32em] text-mist">Sustainability Impact</p>
            <h3 className="mt-2 text-xl font-semibold text-white">Fuel and emissions savings</h3>
          </div>
          <div className="h-80">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={history}>
                <CartesianGrid stroke="rgba(255,255,255,0.08)" vertical={false} />
                <XAxis dataKey="timestamp" tickFormatter={formatTimestamp} stroke="#9db4d1" />
                <YAxis stroke="#9db4d1" />
                <Tooltip
                  formatter={(value) => formatNumber(value, 2)}
                  labelFormatter={formatTimestamp}
                  contentStyle={{ background: "#0e182a", border: "1px solid rgba(255,255,255,0.08)", borderRadius: 16 }}
                />
                <Bar dataKey="fuelSavedLitersPerHour" fill="#3ee98d" radius={[10, 10, 0, 0]} />
                <Bar dataKey="co2ReducedKgPerHour" fill="#37d4ff" radius={[10, 10, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </section>
      </div>
    </div>
  );
}
