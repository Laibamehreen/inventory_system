"use client";

import { useQuery } from "@tanstack/react-query";
import { motion } from "framer-motion";
import { BarChart3, Package, ShoppingCart, TrendingUp } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { Topbar } from "@/components/layout/topbar";
import { StatCard } from "@/components/shared/stat-card";
import { PageWrapper } from "@/components/layout/page-wrapper";
import api from "@/lib/api";
import { DashboardResponse } from "@/types";
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from "recharts";

const months = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];

export default function DashboardPage() {
  const now = new Date();

  const { data: metrics, isLoading } = useQuery<DashboardResponse>({
    queryKey: ["dashboard"],
    queryFn: async () => (await api.get("/api/v1/dashboard")).data,
  });

  const { data: monthlySales } = useQuery({
    queryKey: ["sales-monthly-chart", now.getFullYear()],
    queryFn: async () => {
      const promises = months.map(async (m, i) => {
        try {
          const res = await api.get("/api/v1/sales/monthly", {
            params: { year: now.getFullYear(), month: i + 1, size: 1000 },
          });
          const total = res.data.content?.reduce(
            (sum: number, s: { totalPrice: number }) => sum + (s.totalPrice || 0), 0
          ) || 0;
          return { month: m, revenue: Number(total.toFixed(2)) };
        } catch {
          return { month: m, revenue: 0 };
        }
      });
      return Promise.all(promises);
    },
  });

  return (
    <PageWrapper>
      <Topbar title="Dashboard Overview" />
      <main className="p-6 md:p-8 space-y-8 relative z-10">
        
        {/* Welcome Section */}
        <motion.div 
          initial={{ opacity: 0, y: -10 }} 
          animate={{ opacity: 1, y: 0 }} 
          transition={{ duration: 0.5 }}
          className="space-y-1"
        >
          <h1 className="text-3xl font-bold tracking-tight bg-gradient-to-br from-white to-white/50 bg-clip-text text-transparent">
            Welcome back
          </h1>
          <p className="text-muted-foreground">Here is your inventory and sales performance.</p>
        </motion.div>

        {/* Stat Cards */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {isLoading ? (
            <>
              <Skeleton className="h-32 rounded-2xl bg-white/5 backdrop-blur-md" />
              <Skeleton className="h-32 rounded-2xl bg-white/5 backdrop-blur-md" />
              <Skeleton className="h-32 rounded-2xl bg-white/5 backdrop-blur-md" />
            </>
          ) : (
            <>
              <StatCard
                index={0}
                title="Monthly Sales"
                value={metrics?.currentMonthSalesCount ?? 0}
                icon={ShoppingCart}
                description="Total transactions this month"
              />
              <StatCard
                index={1}
                title="Monthly Revenue"
                value={`$${Number(metrics?.currentMonthRevenue ?? 0).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`}
                icon={TrendingUp}
                description="Gross income this month"
              />
              <StatCard
                index={2}
                title="Total Products"
                value={metrics?.totalProdCount ?? 0}
                icon={Package}
                description="Active items in inventory"
              />
            </>
          )}
        </div>

        {/* Revenue Chart */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6, delay: 0.4, ease: "easeOut" }}
        >
          <Card className="backdrop-blur-xl bg-card border-white/10 shadow-2xl overflow-hidden relative group">
            {/* Ambient glow behind chart */}
            <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-3/4 h-3/4 bg-primary/5 blur-[100px] rounded-full pointer-events-none" />
            
            <CardHeader className="pb-6 relative z-10 border-b border-white/5">
              <div className="flex items-center gap-3">
                <div className="p-2.5 rounded-lg bg-primary/10 border border-primary/20 shadow-inner">
                  <BarChart3 className="h-5 w-5 text-primary" />
                </div>
                <div>
                  <CardTitle className="text-lg font-semibold text-foreground tracking-tight">
                    Revenue Trend
                  </CardTitle>
                  <p className="text-sm text-muted-foreground mt-0.5">
                    Gross performance for {now.getFullYear()}
                  </p>
                </div>
              </div>
            </CardHeader>
            <CardContent className="pt-6 relative z-10">
              {monthlySales ? (
                <ResponsiveContainer width="100%" height={320}>
                  <BarChart data={monthlySales} margin={{ top: 10, right: 10, left: -10, bottom: 0 }}>
                    <defs>
                      <linearGradient id="colorRevenue" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stopColor="hsl(var(--primary))" stopOpacity={1} />
                        <stop offset="100%" stopColor="hsl(var(--primary))" stopOpacity={0.3} />
                      </linearGradient>
                    </defs>
                    <CartesianGrid strokeDasharray="4 4" stroke="hsl(var(--border))" vertical={false} />
                    <XAxis 
                      dataKey="month" 
                      tick={{ fontSize: 13, fill: "hsl(var(--muted-foreground))" }} 
                      tickLine={false}
                      axisLine={false}
                      dy={10}
                    />
                    <YAxis 
                      tick={{ fontSize: 13, fill: "hsl(var(--muted-foreground))" }} 
                      tickLine={false}
                      axisLine={false}
                      tickFormatter={(value) => `$${value}`}
                      dx={-10}
                    />
                    <Tooltip
                      formatter={(v) => [`$${Number(v).toLocaleString()}`, "Revenue"]}
                      cursor={{ fill: "hsl(var(--primary) / 0.1)" }}
                      contentStyle={{ 
                        borderRadius: 12, 
                        border: "1px solid hsl(var(--border))", 
                        backgroundColor: "hsl(var(--card))",
                        backdropFilter: "blur(12px)",
                        fontSize: 13,
                        boxShadow: "0 10px 25px -5px rgba(0, 0, 0, 0.5)"
                      }}
                    />
                    <Bar 
                      dataKey="revenue" 
                      fill="url(#colorRevenue)" 
                      radius={[6, 6, 0, 0]} 
                      barSize={40}
                    />
                  </BarChart>
                </ResponsiveContainer>
              ) : (
                <div className="h-[320px] w-full flex items-center justify-center">
                  <Skeleton className="h-[320px] w-full rounded-xl bg-white/5" />
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </main>
    </PageWrapper>
  );
}
