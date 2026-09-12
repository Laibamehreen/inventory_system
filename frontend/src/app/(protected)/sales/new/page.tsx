"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Loader2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Topbar } from "@/components/layout/topbar";
import { PageWrapper } from "@/components/layout/page-wrapper";
import { useAuth } from "@/lib/auth-context";
import api from "@/lib/api";
import type { PageResponse, ProductData } from "@/types";

export default function RecordSalePage() {
  const { user } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();
  const [loading, setLoading] = useState(false);
  const [productId, setProductId] = useState<string>("");
  const [quantity, setQuantity] = useState("1");
  const [errors, setErrors] = useState<{ productId?: string; quantity?: string }>({});

  const { data: products } = useQuery<PageResponse<ProductData>>({
    queryKey: ["products-all"],
    queryFn: async () => (await api.get("/api/v1/products", { params: { size: 200 } })).data,
  });

  const selectedProduct = products?.content.find((p) => p.id === Number(productId));

  const validate = () => {
    const e: typeof errors = {};
    if (!productId) e.productId = "Select a product";
    if (!quantity || Number(quantity) < 1) e.quantity = "Quantity must be at least 1";
    setErrors(e);
    return Object.keys(e).length === 0;
  };

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validate() || !user) return;
    setLoading(true);
    try {
      await api.post("/api/v1/sales", {
        productId: Number(productId),
        quantity: Number(quantity),
        userId: user.id,
      });
      
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      queryClient.invalidateQueries({ queryKey: ["sales-monthly-chart"] });
      queryClient.invalidateQueries({ queryKey: ["daily-sales"] });
      queryClient.invalidateQueries({ queryKey: ["monthly-sales"] });
      queryClient.invalidateQueries({ queryKey: ["products"] });
      queryClient.invalidateQueries({ queryKey: ["products-all"] });

      toast.success("Sale recorded successfully");
      router.push(user.role === "OWNER" ? "/sales/daily" : "/products");
    } catch (err: unknown) {
      const error = err as { response?: { data?: { message?: string } } };
      toast.error(error?.response?.data?.message || "Failed to record sale");
    } finally {
      setLoading(false);
    }
  };

  return (
    <PageWrapper>
      <Topbar title="Record Sale" />
      <main className="p-6 max-w-lg">
        <Card>
          <CardHeader>
            <CardTitle className="text-base">New Sale</CardTitle>
          </CardHeader>
          <CardContent>
            <form onSubmit={onSubmit} className="space-y-4">
              <div className="space-y-1.5">
                <Label>Product</Label>
                <Select value={productId} onValueChange={(v) => { setProductId(v ?? ""); setErrors({}); }}>
                  <SelectTrigger id="sale-product">
                    <SelectValue placeholder="Select a product..." />
                  </SelectTrigger>
                  <SelectContent>
                    {products?.content.map((p) => (
                      <SelectItem key={p.id} value={String(p.id)}>
                        {p.name} — ${Number(p.price).toFixed(2)} ({p.count} in stock)
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
                {errors.productId && <p className="text-xs text-destructive">{errors.productId}</p>}
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="sale-qty">Quantity</Label>
                <Input
                  id="sale-qty"
                  type="number"
                  min="1"
                  value={quantity}
                  onChange={(e) => setQuantity(e.target.value)}
                />
                {errors.quantity && <p className="text-xs text-destructive">{errors.quantity}</p>}
              </div>

              {selectedProduct && (
                <div className="rounded-lg bg-muted/50 p-3 text-sm space-y-1">
                  <div className="flex justify-between">
                    <span className="text-muted-foreground">Unit Price</span>
                    <span>${Number(selectedProduct.price).toFixed(2)}</span>
                  </div>
                  <div className="flex justify-between font-semibold">
                    <span>Total</span>
                    <span>${(Number(selectedProduct.price) * (Number(quantity) || 0)).toFixed(2)}</span>
                  </div>
                </div>
              )}

              <div className="flex gap-2 pt-2">
                <Button type="button" variant="outline" onClick={() => router.back()}>Cancel</Button>
                <Button type="submit" disabled={loading}>
                  {loading && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  Record Sale
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>
      </main>
    </PageWrapper>
  );
}
