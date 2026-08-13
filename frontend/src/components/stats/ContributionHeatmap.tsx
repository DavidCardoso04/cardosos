"use client";

import { useEffect, useRef, useState } from "react";
import type { ContributionCalendar } from "@/lib/api/types";

function intensity(count: number): number {
  if (count === 0) return 0;
  if (count <= 2) return 0.25;
  if (count <= 5) return 0.5;
  if (count <= 10) return 0.75;
  return 1;
}

export function ContributionHeatmap({ calendar }: { calendar: ContributionCalendar | null }) {
  const svgRef = useRef<SVGSVGElement>(null);
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const el = svgRef.current;
    if (!el) return;
    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setVisible(true);
          observer.disconnect();
        }
      },
      { threshold: 0.2 },
    );
    observer.observe(el);
    return () => observer.disconnect();
  }, []);

  if (!calendar) {
    return <p className="text-body-sm text-ink-faint">○ github indisponível · sem dados de contribuições ainda</p>;
  }

  const monthlyTotals = new Map<string, number>();
  for (const week of calendar.weeks) {
    for (const day of week.contributionDays) {
      const month = day.date.slice(0, 7);
      monthlyTotals.set(month, (monthlyTotals.get(month) ?? 0) + day.contributionCount);
    }
  }

  const weekCount = calendar.weeks.length;

  return (
    <div>
      <svg
        ref={svgRef}
        role="img"
        aria-hidden="true"
        viewBox={`0 0 ${weekCount * 14} 98`}
        className="w-full"
        style={{ maxWidth: weekCount * 14 }}
      >
        {calendar.weeks.map((week, wi) =>
          week.contributionDays.map((day, di) => (
            <rect
              key={`${wi}-${di}`}
              x={wi * 14}
              y={di * 14}
              width={11}
              height={11}
              rx={2}
              fill="var(--color-azulejo)"
              fillOpacity={visible ? intensity(day.contributionCount) || 0.08 : 0}
              style={{ transition: `fill-opacity 300ms var(--ease-out-cardosos) ${(wi / weekCount) * 400}ms` }}
            />
          )),
        )}
      </svg>
      <table className="sr-only">
        <caption>Contribuições por mês</caption>
        <tbody>
          {[...monthlyTotals.entries()].map(([month, total]) => (
            <tr key={month}>
              <th scope="row">{month}</th>
              <td>{total} contribuições</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
