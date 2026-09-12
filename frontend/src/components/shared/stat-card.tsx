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
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.5, delay: index * 0.1, ease: "easeOut" }}
      className="group"
    >
      <Card className={cn(
        "relative overflow-hidden backdrop-blur-xl bg-card border-white/10 shadow-2xl transition-all duration-300",
        "hover:border-primary/50 hover:bg-card/60 hover:shadow-primary/20",
        className
      )}>
        {/* Subtle top glare effect for glassmorphism */}
        <div className="absolute inset-x-0 top-0 h-px bg-gradient-to-r from-transparent via-white/20 to-transparent" />
        
        <CardContent className="p-6 relative z-10">
          <div className="flex items-start justify-between">
            <div className="space-y-1.5">
              <p className="text-sm text-muted-foreground font-medium uppercase tracking-wider">{title}</p>
              <motion.p
                className="text-3xl font-bold tracking-tight text-foreground"
                initial={{ opacity: 0, x: -10 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: index * 0.1 + 0.3, duration: 0.4 }}
              >
                {value}
              </motion.p>
              {description && (
                <p className="text-xs text-muted-foreground/80">{description}</p>
              )}
            </div>
            
            <div className="relative">
              {/* Animated glow behind the icon */}
              <div className="absolute inset-0 bg-primary/20 blur-xl rounded-full scale-150 opacity-0 group-hover:opacity-100 transition-opacity duration-500" />
              
              <div className="p-3 rounded-xl bg-primary/10 border border-primary/20 shadow-inner relative z-10 group-hover:scale-110 group-hover:bg-primary/20 transition-all duration-300">
                <Icon className="h-6 w-6 text-primary" />
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
