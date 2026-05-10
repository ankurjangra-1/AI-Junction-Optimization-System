import { CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import MetricCard from "../components/MetricCard";
import { useTraffic } from "../context/TrafficContext";
import { formatNumber, formatPercent, formatTimestamp } from "../utils/format";

export default function PredictionsPage() {
  const { overview } = useTraffic();
  const snapshot = overview?.currentSnapshot;
  const predictionHistory = overview?.predictionHistory || [];
  const trendSeries = predictionHistory.map((prediction, index) => ({
    timestamp: overview?.recentHistory?.[index]?.timestamp || snapshot?.timestamp,
    predictedDensityScore: prediction.predictedDensityScore,
    expectedWaitSeconds: prediction.expectedWaitSeconds,
    confidence: prediction.confidence,
  }));

  return (
    <div className="space-y-6">
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <MetricCard
          title="Predicted Density"
          value={formatNumber(snapshot?.prediction?.predictedDensityScore, 1)}
          subtitle={`Prediction level: ${snapshot?.prediction?.predictedLevel || "N/A"}`}
          accent="warning"
        />
        <MetricCard
          title="Expected Wait"
          value={`${formatNumber(snapshot?.prediction?.expectedWaitSeconds, 1)} sec`}
          subtitle="Forecast for the next adaptive interval"
          accent="ember"
        />
        <MetricCard
          title="Prediction Confidence"
          value={formatPercent((snapshot?.prediction?.confidence || 0) * 100)}
          subtitle="Model confidence combining live and historical trends"
          accent="glow"
        />
        <MetricCard
          title="Violation Watch"
          value={`${formatNumber(snapshot?.violations?.redLightJumping || 0)} / ${formatNumber(
            snapshot?.violations?.wrongSideDriving || 0
          )}`}
          subtitle="Red-light jumping / wrong-side driving in current frame"
          accent="danger"
        />
      </div>

      <section className="glass-panel rounded-[2rem] p-6">
        <div className="mb-6">
          <p className="text-sm uppercase tracking-[0.32em] text-mist">AI Forecast Curve</p>
          <h3 className="mt-2 text-xl font-semibold text-white">Predicted density and wait evolution</h3>
        </div>
        <div className="h-80">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={trendSeries}>
              <CartesianGrid stroke="rgba(255,255,255,0.08)" vertical={false} />
              <XAxis dataKey="timestamp" tickFormatter={formatTimestamp} stroke="#9db4d1" />
              <YAxis stroke="#9db4d1" />
              <Tooltip
                formatter={(value) => formatNumber(value, 1)}
                labelFormatter={formatTimestamp}
                contentStyle={{ background: "#0e182a", border: "1px solid rgba(255,255,255,0.08)", borderRadius: 16 }}
              />
              <Line type="monotone" dataKey="predictedDensityScore" stroke="#ffd166" strokeWidth={3} dot={false} />
              <Line type="monotone" dataKey="expectedWaitSeconds" stroke="#37d4ff" strokeWidth={3} dot={false} />
              <Line type="monotone" dataKey="confidence" stroke="#3ee98d" strokeWidth={2} dot={false} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </section>

      <section className="glass-panel rounded-[2rem] p-6">
        <div className="mb-6">
          <p className="text-sm uppercase tracking-[0.32em] text-mist">Recommended Action</p>
          <h3 className="mt-2 text-xl font-semibold text-white">Current AI control guidance</h3>
        </div>
        <div className="rounded-3xl border border-white/10 bg-white/5 p-5">
          <p className="text-lg font-semibold text-white">{snapshot?.prediction?.recommendedAction || "Prediction engine warming up."}</p>
          <p className="mt-3 text-sm text-mist">
            Latest trend score: {formatNumber(snapshot?.prediction?.trendScore || 0, 2)}. Updated at {formatTimestamp(snapshot?.timestamp)}.
          </p>
        </div>
      </section>
    </div>
  );
}
