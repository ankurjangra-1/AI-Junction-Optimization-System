import { createContext, useContext, useEffect, useState } from "react";
import { io } from "socket.io-client";
import api from "../services/api";

const TrafficContext = createContext(null);
const SOCKET_URL = import.meta.env.VITE_SOCKET_URL || "http://localhost:9092";
const JUNCTION_ID = "JUNCTION-01";

function makeHistoryPoint(snapshot) {
  return {
    timestamp: snapshot.timestamp,
    densityScore: snapshot.densityScore,
    averageWaitSeconds: snapshot.analytics?.averageWaitSeconds ?? 0,
    totalVehicles: snapshot.vehicleCounts?.total ?? 0,
    fuelSavedLitersPerHour: snapshot.analytics?.fuelSavedLitersPerHour ?? 0,
    co2ReducedKgPerHour: snapshot.analytics?.co2ReducedKgPerHour ?? 0,
    congestionLevel: snapshot.congestionLevel,
  };
}

function makeSignalPoint(snapshot) {
  return {
    timestamp: snapshot.timestamp,
    greenDirection: snapshot.signalPlan?.greenDirection,
    mode: snapshot.signalPlan?.mode,
    cycleLengthSeconds: snapshot.signalPlan?.cycleLengthSeconds,
    densityScore: snapshot.densityScore,
    reason: snapshot.signalPlan?.reasoning,
  };
}

function makeEmergencyPoint(snapshot) {
  return {
    active: snapshot.emergency?.active,
    direction: snapshot.emergency?.direction,
    type: snapshot.emergency?.type,
    status: snapshot.emergency?.status,
    priorityScore: snapshot.emergency?.priorityScore,
    details: snapshot.emergency?.details,
    detectedAt: snapshot.emergency?.detectedAt || snapshot.timestamp,
  };
}

function makePredictionPoint(snapshot) {
  return {
    predictedLevel: snapshot.prediction?.predictedLevel,
    predictedDensityScore: snapshot.prediction?.predictedDensityScore,
    expectedWaitSeconds: snapshot.prediction?.expectedWaitSeconds,
    confidence: snapshot.prediction?.confidence,
    trendScore: snapshot.prediction?.trendScore,
    recommendedAction: snapshot.prediction?.recommendedAction,
  };
}

function mergeSnapshot(previousOverview, snapshot) {
  if (!previousOverview) {
    return previousOverview;
  }

  const recentHistory = [...(previousOverview.recentHistory || []), makeHistoryPoint(snapshot)].slice(-20);
  const signalHistory = [...(previousOverview.signalHistory || []), makeSignalPoint(snapshot)].slice(-10);
  const emergencyHistory = [...(previousOverview.emergencyHistory || []), makeEmergencyPoint(snapshot)].slice(-10);
  const predictionHistory = [...(previousOverview.predictionHistory || []), makePredictionPoint(snapshot)].slice(-10);

  return {
    ...previousOverview,
    currentSnapshot: snapshot,
    recentHistory,
    signalHistory,
    emergencyHistory,
    predictionHistory,
  };
}

export function TrafficProvider({ children }) {
  const [overview, setOverview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [isSocketConnected, setIsSocketConnected] = useState(false);

  const refreshOverview = async () => {
    try {
      const { data } = await api.get(`/dashboard/overview?junctionId=${JUNCTION_ID}`);
      setOverview(data);
      setError("");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Unable to load live junction overview.");
    } finally {
      setLoading(false);
    }
  };

  const runScenario = async (scenario) => {
    try {
      const { data } = await api.post("/simulation/tick", { junctionId: JUNCTION_ID, scenario });
      setOverview((current) => mergeSnapshot(current, data));
      setError("");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Simulation request failed.");
    }
  };

  useEffect(() => {
    refreshOverview();
    const socket = io(SOCKET_URL, {
      transports: ["websocket"],
      reconnectionDelayMax: 4000,
    });

    socket.on("connect", () => setIsSocketConnected(true));
    socket.on("disconnect", () => setIsSocketConnected(false));
    socket.on("junction:update", (snapshot) => {
      setOverview((current) => mergeSnapshot(current, snapshot));
      setLoading(false);
    });

    const pollId = window.setInterval(refreshOverview, 25000);

    return () => {
      window.clearInterval(pollId);
      socket.disconnect();
    };
  }, []);

  const value = {
    junctionId: JUNCTION_ID,
    overview,
    loading,
    error,
    isSocketConnected,
    refreshOverview,
    runScenario,
  };

  return <TrafficContext.Provider value={value}>{children}</TrafficContext.Provider>;
}

export function useTraffic() {
  const context = useContext(TrafficContext);
  if (!context) {
    throw new Error("useTraffic must be used within TrafficProvider");
  }
  return context;
}
