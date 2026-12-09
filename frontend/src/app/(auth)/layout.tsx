import { WarmBackdrop } from "@/shared/ui/warm-backdrop";

export default function AuthLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <main className="relative isolate flex min-h-dvh items-center justify-center p-4">
      <WarmBackdrop />
      {children}
    </main>
  );
}
