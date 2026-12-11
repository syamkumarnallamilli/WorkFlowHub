import type { Metadata } from "next";
import "./globals.css";
import { QueryProvider } from "@/lib/query/QueryProvider";
import { SessionBootstrap } from "@/features/auth/SessionBootstrap";

export const metadata: Metadata = {
  title: "WorkFlowHub",
  description: "Project and team management platform",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body>
        <QueryProvider>
          <SessionBootstrap />
          {children}
        </QueryProvider>
      </body>
    </html>
  );
}
