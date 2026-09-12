"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useAuth } from "@/lib/auth-context";
import { cn } from "@/lib/utils";
import { motion } from "framer-motion";
import {
  LayoutDashboard,
  Package,
  ShoppingCart,
  Users,
  BarChart3,
  CalendarDays,
  LogOut,
  Boxes,
} from "lucide-react";

const ownerNav = [
  { href: "/dashboard", label: "Dashboard", icon: LayoutDashboard },
  { href: "/products", label: "Products", icon: Package },
  { href: "/sales/new", label: "Record Sale", icon: ShoppingCart },
  { href: "/sales/daily", label: "Daily Sales", icon: CalendarDays },
  { href: "/sales/monthly", label: "Monthly Sales", icon: BarChart3 },
  { href: "/users", label: "Users", icon: Users },
];

const salesUserNav = [
  { href: "/products", label: "Products", icon: Package },
  { href: "/sales/new", label: "Record Sale", icon: ShoppingCart },
];

export function Sidebar() {
  const { user, logout } = useAuth();
  const pathname = usePathname();
  const nav = user?.role === "OWNER" ? ownerNav : salesUserNav;

  return (
    <motion.aside
      initial={{ x: -40, opacity: 0 }}
      animate={{ x: 0, opacity: 1 }}
      transition={{ duration: 0.35, ease: "easeOut" }}
      className="flex flex-col w-60 min-h-screen bg-sidebar border-r border-sidebar-border"
    >
      {/* Logo */}
      <div className="flex items-center gap-2 px-6 py-5 border-b border-sidebar-border">
        <div className="p-1.5 rounded-lg bg-primary">
          <Boxes className="h-5 w-5 text-primary-foreground" />
        </div>
        <span className="font-semibold text-base tracking-tight">Inventory</span>
      </div>

      {/* Role badge */}
      <div className="px-6 py-3">
        <span className="text-xs font-medium text-muted-foreground uppercase tracking-wider">
          {user?.role === "OWNER" ? "Owner" : "Sales User"}
        </span>
      </div>

      {/* Nav links */}
      <nav className="flex-1 px-3 space-y-0.5">
        {nav.map(({ href, label, icon: Icon }) => {
          const active = pathname === href || pathname.startsWith(href + "/");
          return (
            <Link key={href} href={href}>
              <span
                className={cn(
                  "flex items-center gap-3 px-3 py-2 rounded-md text-sm font-medium transition-colors cursor-pointer",
                  active
                    ? "bg-primary text-primary-foreground"
                    : "text-muted-foreground hover:text-foreground hover:bg-muted"
                )}
              >
                <Icon className="h-4 w-4 shrink-0" />
                {label}
              </span>
            </Link>
          );
        })}
      </nav>

      {/* User + logout */}
      <div className="px-3 py-4 border-t border-sidebar-border">
        <div className="flex items-center gap-3 px-3 py-2 mb-1">
          <div className="h-7 w-7 rounded-full bg-primary/10 flex items-center justify-center text-xs font-bold text-primary">
            {user?.username?.[0]?.toUpperCase()}
          </div>
          <span className="text-sm font-medium truncate">{user?.username}</span>
        </div>
        <button
          onClick={logout}
          className="flex items-center gap-3 px-3 py-2 w-full text-sm text-muted-foreground hover:text-destructive hover:bg-destructive/5 rounded-md transition-colors"
        >
          <LogOut className="h-4 w-4" />
          Logout
        </button>
      </div>
    </motion.aside>
  );
}
