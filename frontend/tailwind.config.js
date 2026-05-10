/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        ink: "#08111f",
        steel: "#15273d",
        mist: "#9db4d1",
        glow: "#37d4ff",
        ember: "#ff8d5c",
        emerald: "#3ee98d",
        danger: "#ff5d73",
        warning: "#ffd166",
      },
      boxShadow: {
        neon: "0 0 40px rgba(55, 212, 255, 0.18)",
      },
      animation: {
        float: "float 5s ease-in-out infinite",
        pulseGlow: "pulseGlow 3s ease-in-out infinite",
        drift: "drift 14s linear infinite",
      },
      keyframes: {
        float: {
          "0%, 100%": { transform: "translateY(0px)" },
          "50%": { transform: "translateY(-8px)" },
        },
        pulseGlow: {
          "0%, 100%": { boxShadow: "0 0 0 rgba(62, 233, 141, 0.15)" },
          "50%": { boxShadow: "0 0 24px rgba(62, 233, 141, 0.35)" },
        },
        drift: {
          "0%": { transform: "translateX(-10%) rotate(0deg)" },
          "100%": { transform: "translateX(110%) rotate(360deg)" },
        },
      },
    },
  },
  plugins: [],
};
