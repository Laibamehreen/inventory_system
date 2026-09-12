"use client";

import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { motion } from "framer-motion";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Skeleton } from "@/components/ui/skeleton";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Topbar } from "@/components/layout/topbar";
import { PageWrapper } from "@/components/layout/page-wrapper";
import api from "@/lib/api";
import { PageResponse, SaleResponse } from "@/types";

const months = ["January","February","March","April","May","June","July","August","September","October","November","December"];
const currentYear = new Date().getFullYear();
const years = Array.from({ length: 5 }, (_, i) => currentYear - i);

export default function MonthlySalesPage() {
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [page, setPage] = useState(0);

  const { data, isLoading } = useQuery<PageResponse<SaleResponse>>({
    queryKey: ["monthly-sales", year, month, page],
    queryFn: async () =>
      (await api.get("/api/v1/sales/monthly", { params: { year, month, page, size: 10 } })).data,
  });

  const totalRevenue = data?.content.reduce((sum, s) => sum + Number(s.totalPrice), 0) ?? 0;

  return (
    <PageWrapper>
      <Topbar title="Monthly Sales" />
      <main className="p-6 space-y-4">
        {/* Filters */}
        <div className="flex items-center gap-3">
          <Select value={String(month)} onValueChange={(v) => { setMonth(Number(v)); setPage(0); }}>
            <SelectTrigger className="w-36">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {months.map((m, i) => (
                <SelectItem key={i + 1} value={String(i + 1)}>{m}</SelectItem>
              ))}
            </SelectContent>
          </Select>
          <Select value={String(year)} onValueChange={(v) => { setYear(Number(v)); setPage(0); }}>
            <SelectTrigger className="w-28">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {years.map(y => (
                <SelectItem key={y} value={String(y)}>{y}</SelectItem>
              ))}
            </SelectContent>
          </Select>
          {data && (
            <div className="text-sm text-muted-foreground ml-2">
              <span>{data.totalElements} sales · </span>
              <span className="font-medium text-foreground">Revenue: ${totalRevenue.toFixed(2)}</span>
            </div>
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
                  <TableHead>Date</TableHead>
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
                        No sales found for {months[month - 1]} {year}.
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
                        {new Date(s.saleDate).toLocaleDateString()}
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
