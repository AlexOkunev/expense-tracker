import type { Metadata } from "next";
import { Nunito } from "next/font/google";
import "./globals.css";

const nunito = Nunito({ subsets: ["latin", "cyrillic"], variable: "--font-nunito" });

export const metadata: Metadata = {
  title: "Expense Tracker",
  description: "Учёт личных расходов",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="ru" className={nunito.variable}>
      <body className="min-h-dvh font-sans antialiased">{children}</body>
    </html>
  );
}
