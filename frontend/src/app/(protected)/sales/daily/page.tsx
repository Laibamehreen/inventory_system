"use client";

import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { motion } from "framer-motion";
import { CalendarDays } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Card, CardContent } from "@/components/ui/card";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Skeleton } from "@/components/ui/skeleton";
import { Topbar } from "@/components/layout/topbar";
import { PageWrapper } from "@/components/layout/page-wrapper";
import api from "@/lib/api";
import { PageResponse, SaleResponse } from "@/types";

export default function DailySalesPage() {
  const today = new Date().toISOString().split("T")[0];
  const [date, setDate] = useState(today);
  const [page, setPage] = useState(0);

  const { data, isLoading } = useQuery<PageResponse<SaleResponse>>({
    queryKey: ["daily-sales", date, page],
    queryFn: async () =>
      (await api.get("/api/v1/sales/daily", { params: { date, page, size: 10 } })).data,
    enabled: !!date,
  });

  return (
    <PageWrapper>
      <Topbar title="Daily Sales" />
      <main className="p-6 space-y-4">
        <div className="flex items-center gap-3">
          <div className="relative">
            <CalendarDays className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
            <Input
              type="date"
              value={date}
              onChange={(e) => { setDate(e.target.value); setPage(0); }}
              className="pl-9 w-44"
            />
          </div>
          {data && (
            <p className="text-sm text-muted-foreground">
              {data.totalElements} sale{data.totalElements !== 1 ? "s" : ""} on {date}
            </p>
          )}
        </div>

        <Card>
          <CardContent className="p-0">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Product</TableHead>
                  <TableHead>Sales User</TableHead>
                  <TableHead>Qty</TableHead>
                  <TableHead>Unit Price</TableHead>
                  <TableHead>Total</TableHead>
                  <TableHead>Time</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {isLoading
                  ? Array.from({ length: 5 }).map((_, i) => (
                      <TableRow key={i}>
                        {Array.from({ length: 6 }).map((_, j) => (
                          <TableCell key={j}><Skeleton className="h-4 w-full" /></TableCell>
                        ))}
                      </TableRow>
                    ))
                  : data?.content.length === 0
                  ? (
                    <TableRow>
                      <TableCell colSpan={6} className="text-center text-muted-foreground py-10">
                        No sales found for this date.
                      </TableCell>
                    </TableRow>
                  )
                  : data?.content.map((s, i) => (
                    <motion.tr
                      key={s.id}
                      initial={{ opacity: 0, y: 4 }}
                      animate={{ opacity: 1, y: 0 }}
                      transition={{ delay: i * 0.04 }}
                      className="border-b last:border-0"
                    >
                      <TableCell className="font-medium">{s.productName}</TableCell>
                      <TableCell className="text-muted-foreground">{s.username}</TableCell>
                      <TableCell>{s.quantity}</TableCell>
                      <TableCell>${Number(s.unitPrice).toFixed(2)}</TableCell>
                      <TableCell className="font-semibold">${Number(s.totalPrice).toFixed(2)}</TableCell>
                      <TableCell className="text-muted-foreground text-xs">
                        {new Date(s.saleDate).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}
                      </TableCell>
                    </motion.tr>
                  ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>

        {data && data.totalPages > 1 && (
          <div className="flex items-center justify-end gap-2 text-sm">
            <Button variant="outline" size="sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}>Previous</Button>
            <span className="text-muted-foreground">Page {page + 1} of {data.totalPages}</span>
            <Button variant="outline" size="sm" disabled={page >= data.totalPages - 1} onClick={() => setPage(p => p + 1)}>Next</Button>
          </div>
        )}
      </main>
    </PageWrapper>
  );
}
