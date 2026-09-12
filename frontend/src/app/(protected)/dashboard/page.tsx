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
      <main className="p-6 md:p-8 space-y-8">
        
        {/* Welcome Section */}
        <motion.div 
          initial={{ opacity: 0, y: -10 }} 
          animate={{ opacity: 1, y: 0 }} 
          transition={{ duration: 0.4 }}
          className="space-y-1.5"
        >
          <h1 className="text-2xl font-semibold tracking-tight text-foreground">
            Welcome back
          </h1>
          <p className="text-sm text-muted-foreground">Here is your inventory and sales performance.</p>
        </motion.div>

        {/* Stat Cards */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {isLoading ? (
            <>
              <Skeleton className="h-[120px] rounded-xl" />
              <Skeleton className="h-[120px] rounded-xl" />
              <Skeleton className="h-[120px] rounded-xl" />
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
          initial={{ opacity: 0, y: 15 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.2, ease: "easeOut" }}
        >
          <Card className="shadow-sm border-border">
            <CardHeader className="pb-6 border-b border-border/50">
              <div className="flex items-center gap-2.5">
                <div className="p-2 rounded-md bg-secondary text-secondary-foreground">
                  <BarChart3 className="h-4 w-4" />
                </div>
                <div>
                  <CardTitle className="text-base font-medium text-foreground">
                    Revenue Trend
                  </CardTitle>
                  <p className="text-xs text-muted-foreground mt-0.5">
                    Gross performance for {now.getFullYear()}
                  </p>
                </div>
              </div>
            </CardHeader>
            <CardContent className="pt-6">
              {monthlySales ? (
                <ResponsiveContainer width="100%" height={320}>
                  <BarChart data={monthlySales} margin={{ top: 10, right: 10, left: 10, bottom: 0 }}>
                    <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" vertical={false} />
                    <XAxis 
                      dataKey="month" 
                      tick={{ fontSize: 12, fill: "var(--muted-foreground)" }} 
                      tickLine={false}
                      axisLine={false}
                      dy={10}
                    />
                    <YAxis 
                      tick={{ fontSize: 12, fill: "var(--muted-foreground)" }} 
                      tickLine={false}
                      axisLine={false}
                      width={60}
                      tickFormatter={(value) => {
                        if (value >= 1000000) return `$${(value / 1000000).toFixed(1)}M`;
                        if (value >= 1000) return `$${(value / 1000).toFixed(0)}k`;
                        return `$${value}`;
                      }}
                      dx={-5}
                    />
                    <Tooltip
                      formatter={(v) => [`$${Number(v).toLocaleString()}`, "Revenue"]}
                      cursor={{ fill: "var(--secondary)" }}
                      contentStyle={{ 
                        borderRadius: 8, 
                        border: "1px solid var(--border)", 
                        backgroundColor: "var(--card)",
                        color: "var(--foreground)",
                        fontSize: 12,
                        boxShadow: "0 4px 6px -1px rgb(0 0 0 / 0.1)"
                      }}
                    />
                    <Bar 
                      dataKey="revenue" 
                      fill="var(--foreground)" 
                      radius={[4, 4, 0, 0]} 
                      barSize={32}
                    />
                  </BarChart>
                </ResponsiveContainer>
              ) : (
                <div className="h-[320px] w-full flex items-center justify-center">
                  <Skeleton className="h-[320px] w-full rounded-lg" />
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </main>
    </PageWrapper>
  );
}
