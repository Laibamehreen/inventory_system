"use client";

import { motion } from "framer-motion";
import { Card, CardContent } from "@/components/ui/card";
import { LucideIcon } from "lucide-react";
import { cn } from "@/lib/utils";

interface StatCardProps {
  title: string;
  value: string | number;
  icon: LucideIcon;
  description?: string;
  index?: number;
  className?: string;
}

export function StatCard({ title, value, icon: Icon, description, index = 0, className }: StatCardProps) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 15 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.4, delay: index * 0.1, ease: "easeOut" }}
      className="group"
    >
      <Card className={cn(
        "relative overflow-hidden bg-card border-border shadow-sm transition-all duration-300",
        "hover:border-primary/30 hover:shadow-md hover:-translate-y-1",
        className
      )}>
        <CardContent className="p-6 relative z-10">
          <div className="flex items-start justify-between">
            <div className="space-y-1">
              <p className="text-sm text-muted-foreground font-medium">{title}</p>
              <motion.p
                className="text-2xl font-semibold tracking-tight text-foreground"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                transition={{ delay: index * 0.1 + 0.2, duration: 0.4 }}
              >
                {value}
              </motion.p>
              {description && (
                <p className="text-xs text-muted-foreground">{description}</p>
              )}
            </div>
            
            <div className="p-2.5 rounded-md bg-secondary text-secondary-foreground transition-colors duration-300 group-hover:bg-primary group-hover:text-primary-foreground">
              <Icon className="h-5 w-5" />
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
