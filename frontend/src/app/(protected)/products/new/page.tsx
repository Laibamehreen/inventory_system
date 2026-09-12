"use client";

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Loader2, Upload, X } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Topbar } from "@/components/layout/topbar";
import { PageWrapper } from "@/components/layout/page-wrapper";
import { useAuth } from "@/lib/auth-context";
import api from "@/lib/api";

interface FormState {
  name: string;
  sku: string;
  price: string;
  count: string;
}

export default function AddProductPage() {
  const { user } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();
  const [loading, setLoading] = useState(false);
  const [imageFile, setImageFile] = useState<File | null>(null);
  const [preview, setPreview] = useState<string | null>(null);
  const fileRef = useRef<HTMLInputElement>(null);
  const [form, setForm] = useState<FormState>({ name: "", sku: "", price: "", count: "" });
  const [errors, setErrors] = useState<Partial<FormState>>({});

  useEffect(() => {
    if (user && user.role !== "OWNER") router.replace("/products");
  }, [user, router]);

  const set = (k: keyof FormState) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((f) => ({ ...f, [k]: e.target.value }));

  const validate = () => {
    const e: Partial<FormState> = {};
    if (!form.name.trim()) e.name = "Name is required";
    if (!form.sku.trim()) e.sku = "SKU is required";
    if (!form.price || Number(form.price) <= 0) e.price = "Price must be > 0";
    if (form.count === "" || Number(form.count) < 0) e.count = "Count cannot be negative";
    setErrors(e);
    return Object.keys(e).length === 0;
  };

  const handleImage = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) { setImageFile(file); setPreview(URL.createObjectURL(file)); }
  };

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validate()) return;
    setLoading(true);
    try {
      const payload = { name: form.name, sku: form.sku, price: Number(form.price), count: Number(form.count) };
      const fd = new FormData();
      fd.append("product", new Blob([JSON.stringify(payload)], { type: "application/json" }));
      if (imageFile) fd.append("image", imageFile);
      await api.post("/api/v1/products", fd, { headers: { "Content-Type": "multipart/form-data" } });
      
      queryClient.invalidateQueries({ queryKey: ["products"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      
      toast.success("Product added successfully");
      router.push("/products");
    } catch (err: unknown) {
      const error = err as { response?: { data?: { message?: string } } };
      toast.error(error?.response?.data?.message || "Failed to add product");
    } finally {
      setLoading(false);
    }
  };

  return (
    <PageWrapper>
      <Topbar title="Add Product" />
      <main className="p-6 max-w-lg">
        <Card>
          <CardHeader>
            <CardTitle className="text-base">New Product</CardTitle>
          </CardHeader>
          <CardContent>
            <form onSubmit={onSubmit} className="space-y-4">
              <div className="space-y-1.5">
                <Label htmlFor="prod-name">Product Name</Label>
                <Input id="prod-name" placeholder="e.g. Laptop Stand" value={form.name} onChange={set("name")} />
                {errors.name && <p className="text-xs text-destructive">{errors.name}</p>}
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="prod-sku">SKU</Label>
                <Input id="prod-sku" placeholder="e.g. LS-001" value={form.sku} onChange={set("sku")} />
                {errors.sku && <p className="text-xs text-destructive">{errors.sku}</p>}
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div className="space-y-1.5">
                  <Label htmlFor="prod-price">Price ($)</Label>
                  <Input id="prod-price" type="number" step="0.01" min="0" value={form.price} onChange={set("price")} />
                  {errors.price && <p className="text-xs text-destructive">{errors.price}</p>}
                </div>
                <div className="space-y-1.5">
                  <Label htmlFor="prod-count">Stock Count</Label>
                  <Input id="prod-count" type="number" min="0" value={form.count} onChange={set("count")} />
                  {errors.count && <p className="text-xs text-destructive">{errors.count}</p>}
                </div>
              </div>

              <div className="space-y-2">
                <p className="text-sm font-medium">Product Image (optional)</p>
                {preview ? (
                  <div className="relative w-24 h-24">
                    <img src={preview} alt="preview" className="w-24 h-24 rounded-lg object-cover border" />
                    <button
                      type="button"
                      onClick={() => { setPreview(null); setImageFile(null); }}
                      className="absolute -top-2 -right-2 bg-destructive text-white rounded-full h-5 w-5 flex items-center justify-center"
                    >
                      <X className="h-3 w-3" />
                    </button>
                  </div>
                ) : (
                  <button
                    type="button"
                    onClick={() => fileRef.current?.click()}
                    className="flex items-center gap-2 border-2 border-dashed rounded-lg px-4 py-3 text-sm text-muted-foreground hover:border-primary hover:text-primary transition-colors w-full"
                  >
                    <Upload className="h-4 w-4" /> Upload image
                  </button>
                )}
                <input ref={fileRef} type="file" accept="image/*" className="hidden" onChange={handleImage} />
              </div>

              <div className="flex gap-2 pt-2">
                <Button type="button" variant="outline" onClick={() => router.back()}>Cancel</Button>
                <Button type="submit" disabled={loading}>
                  {loading && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  Add Product
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>
      </main>
    </PageWrapper>
  );
}
