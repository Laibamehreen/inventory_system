"use client";

import { useAuth } from "@/lib/auth-context";
import { Bell } from "lucide-react";

interface TopbarProps {
  title: string;
}

export function Topbar({ title }: TopbarProps) {
  const { user } = useAuth();
  return (
    <header className="h-14 flex items-center justify-between px-6 border-b bg-background/80 backdrop-blur-sm sticky top-0 z-10">
      <h1 className="text-sm font-semibold text-foreground">{title}</h1>
      <div className="flex items-center gap-3">
        <button className="p-1.5 rounded-md text-muted-foreground hover:text-foreground hover:bg-muted transition-colors">
          <Bell className="h-4 w-4" />
        </button>
        <div className="h-7 w-7 rounded-full bg-primary/10 flex items-center justify-center text-xs font-bold text-primary">
          {user?.username?.[0]?.toUpperCase()}
        </div>
      </div>
    </header>
  );
}
