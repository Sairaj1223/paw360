import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Sends /api/... requests from the website to the Spring Boot backend.
  rewrites() {
    return [
      {
        source: "/api/:path*",
        destination: `${process.env.BACKEND_URL ?? "http://127.0.0.1:8080"}/api/:path*`,
      },
    ];
  },
  cacheComponents: true,
  partialPrefetching: true,
  experimental: {
    // The AI assistant can need longer than the usual 30 seconds.
    proxyTimeout: 60_000,
  },
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
};

export default nextConfig;
