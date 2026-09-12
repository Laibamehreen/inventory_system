"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { motion } from "framer-motion";
import { toast } from "sonner";
import { Plus, UserCheck, UserX, Loader2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent } from "@/components/ui/card";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";
import { Topbar } from "@/components/layout/topbar";
import { PageWrapper } from "@/components/layout/page-wrapper";
import { useAuth } from "@/lib/auth-context";
import api from "@/lib/api";
import type { UserResponse } from "@/types";

export default function UsersPage() {
  const { user } = useAuth();
  const router = useRouter();
  const queryClient = useQueryClient();
  const [open, setOpen] = useState(false);
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [formErrors, setFormErrors] = useState<{ username?: string; password?: string }>({});

  useEffect(() => {
    if (user && user.role !== "OWNER") router.replace("/products");
  }, [user, router]);

  const { data: users = [], isLoading } = useQuery<UserResponse[]>({
    queryKey: ["users"],
    queryFn: async () => [],
    initialData: [],
  });

  const toggleStatus = useMutation({
    mutationFn: async ({ userId, enabled }: { userId: number; enabled: boolean }) =>
      (await api.patch(`/api/v1/users/${userId}/status`, { enabled })).data as UserResponse,
    onSuccess: (updated: UserResponse) => {
      queryClient.setQueryData<UserResponse[]>(["users"], (old = []) =>
        old.map((u) => (u.id === updated.id ? updated : u))
      );
      toast.success(`User ${updated.enabled ? "enabled" : "disabled"}`);
    },
    onError: () => toast.error("Failed to update status"),
  });

  const validate = () => {
    const e: typeof formErrors = {};
    if (!username.trim() || username.length < 3) e.username = "Min 3 characters";
    if (!password || password.length < 8) e.password = "Min 8 characters";
    setFormErrors(e);
    return Object.keys(e).length === 0;
  };

  const createUser = useMutation({
    mutationFn: async () => {
      const fd = new FormData();
      fd.append("user", new Blob([JSON.stringify({ username, password })], { type: "application/json" }));
      return (await api.post("/api/v1/users/sales-user", fd, {
        headers: { "Content-Type": "multipart/form-data" },
      })).data as UserResponse;
    },
    onSuccess: (newUser: UserResponse) => {
      queryClient.setQueryData<UserResponse[]>(["users"], (old = []) => [newUser, ...old]);
      toast.success("Sales user created");
      setOpen(false);
      setUsername("");
      setPassword("");
    },
    onError: (err: unknown) => {
      const error = err as { response?: { data?: { message?: string } } };
      toast.error(error?.response?.data?.message || "Failed to create user");
    },
  });

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault();
    if (validate()) createUser.mutate();
  };

  return (
    <PageWrapper>
      <Topbar title="Users" />
      <main className="p-6 space-y-4">
        <div className="flex items-center justify-between">
          <p className="text-sm text-muted-foreground">Manage your sales team</p>
          <Dialog open={open} onOpenChange={setOpen}>
            <DialogTrigger render={
              <Button size="sm" className="gap-2" id="add-user-btn">
                <Plus className="h-4 w-4" /> Add Sales User
              </Button>
            } />
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Create Sales User</DialogTitle>
              </DialogHeader>
              <form onSubmit={handleCreate} className="space-y-4 pt-2">
                <div className="space-y-1.5">
                  <Label htmlFor="new-username">Username</Label>
                  <Input id="new-username" placeholder="salesuser01" value={username} onChange={(e) => setUsername(e.target.value)} />
                  {formErrors.username && <p className="text-xs text-destructive">{formErrors.username}</p>}
                </div>
                <div className="space-y-1.5">
                  <Label htmlFor="new-password">Password</Label>
                  <Input id="new-password" type="password" placeholder="••••••••" value={password} onChange={(e) => setPassword(e.target.value)} />
                  {formErrors.password && <p className="text-xs text-destructive">{formErrors.password}</p>}
                </div>
                <Button type="submit" className="w-full" disabled={createUser.isPending}>
                  {createUser.isPending && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  Create User
                </Button>
              </form>
            </DialogContent>
          </Dialog>
        </div>

        <Card>
          <CardContent className="p-0">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Username</TableHead>
                  <TableHead>Role</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {isLoading
                  ? Array.from({ length: 3 }).map((_, i) => (
                      <TableRow key={i}>
                        {Array.from({ length: 4 }).map((_, j) => (
                          <TableCell key={j}><Skeleton className="h-4 w-full" /></TableCell>
                        ))}
                      </TableRow>
                    ))
                  : users.length === 0
                  ? (
                    <TableRow>
                      <TableCell colSpan={4} className="text-center text-muted-foreground py-10">
                        No sales users yet. Create one to get started.
                      </TableCell>
                    </TableRow>
                  )
                  : users.map((u, i) => (
                    <motion.tr
                      key={u.id}
                      initial={{ opacity: 0, y: 4 }}
                      animate={{ opacity: 1, y: 0 }}
                      transition={{ delay: i * 0.05 }}
                      className="border-b last:border-0"
                    >
                      <TableCell className="font-medium">
                        <div className="flex items-center gap-2">
                          <div className="h-7 w-7 rounded-full bg-primary/10 flex items-center justify-center text-xs font-bold text-primary">
                            {u.username[0].toUpperCase()}
                          </div>
                          {u.username}
                        </div>
                      </TableCell>
                      <TableCell>
                        <Badge variant="outline" className="text-xs">{u.role}</Badge>
                      </TableCell>
                      <TableCell>
                        <Badge variant={u.enabled ? "secondary" : "destructive"} className="text-xs">
                          {u.enabled ? "Active" : "Disabled"}
                        </Badge>
                      </TableCell>
                      <TableCell className="text-right">
                        <Button
                          variant="ghost"
                          size="sm"
                          className="gap-1.5 text-xs"
                          disabled={toggleStatus.isPending}
                          onClick={() => toggleStatus.mutate({ userId: u.id, enabled: !u.enabled })}
                        >
                          {u.enabled
                            ? <><UserX className="h-3.5 w-3.5" /> Disable</>
                            : <><UserCheck className="h-3.5 w-3.5" /> Enable</>}
                        </Button>
                      </TableCell>
                    </motion.tr>
                  ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </main>
    </PageWrapper>
  );
}
