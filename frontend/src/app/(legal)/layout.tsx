import { WarmBackdrop } from "@/shared/ui/warm-backdrop";

export default function LegalLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <main className="relative isolate flex min-h-dvh items-start justify-center px-4 py-10">
      <WarmBackdrop />
      {children}
    </main>
  );
}
