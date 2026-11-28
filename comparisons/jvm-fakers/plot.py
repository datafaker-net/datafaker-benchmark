import argparse
import json
from math import floor, log10
from pathlib import Path

import matplotlib

matplotlib.use("Agg")

from matplotlib import pyplot as plt
from matplotlib.lines import Line2D
from matplotlib.ticker import FuncFormatter, LogLocator, NullLocator


LIBRARIES = (
    ("datafaker-2", "Datafaker 2.x", "#087f8c", "o"),
    ("datafaker-3", "Datafaker 3.x snapshot", "#4f46b5", "D"),
    ("kotlin-faker", "Kotlin Faker RC", "#ba5718", "^"),
    ("jfairy", "JFairy", "#45566e", "s"),
)
WORKLOADS = (
    ("firstName", "First name"),
    ("fullName", "Full name"),
    ("streetAddress", "Street address"),
)


def read_scores(results: Path, library: str) -> dict[str, float]:
    rows = json.loads((results / f"{library}.json").read_text())
    scores = {}
    for row in rows:
        metric = row["primaryMetric"]
        if row["mode"] != "avgt" or metric["scoreUnit"] != "us/op":
            raise ValueError(f"Expected average microseconds per operation in {library}.json")
        scores[row["benchmark"].rsplit(".", 1)[-1]] = metric["score"]
    return scores


def plot(results: Path, output: Path) -> None:
    scores = {key: read_scores(results, key) for key, _, _, _ in LIBRARIES}
    means = [scores[library][workload] for library in scores for workload, _ in WORKLOADS]
    background = "#f8fafc"
    text_color = "#172b45"
    muted = "#43546c"

    fig, ax = plt.subplots(figsize=(11.4, 6.2), facecolor=background)
    fig.subplots_adjust(left=0.176, right=0.946, top=0.775, bottom=0.14)
    ax.set_facecolor(background)
    ax.set_xscale("log")
    ax.set_xlim(10 ** floor(log10(min(means))), max(means) * 1.9)
    ax.set_ylim(-1.5, 10.3)
    ax.xaxis.set_major_locator(LogLocator(base=10))
    ax.xaxis.set_major_formatter(FuncFormatter(lambda value, _: f"{value:g}"))
    ax.xaxis.set_minor_locator(NullLocator())
    ax.grid(axis="x", color="#d4dee9", linewidth=0.8)
    ax.set_axisbelow(True)
    ax.tick_params(axis="both", length=0, pad=9, labelsize=10, colors=muted)
    for spine in ax.spines.values():
        spine.set_visible(False)

    centers = (8.8, 4.4, 0)
    ax.set_yticks(centers, [label for _, label in WORKLOADS], fontweight="bold", color=text_color)
    for index, ((workload, _), center) in enumerate(zip(WORKLOADS, centers)):
        if index % 2 == 0:
            ax.axhspan(center - 1.45, center + 1.45, color="#eaf0f7", zorder=0)
        for (library, _, color, marker), offset in zip(LIBRARIES, (1.02, 0.34, -0.34, -1.02)):
            score = scores[library][workload]
            y = center + offset
            ax.scatter(score, y, marker=marker, color=color, s=58, zorder=3)
            ax.annotate(f"{score:.3g}", (score, y), xytext=(10, 0), textcoords="offset points",
                        va="center", color=text_color, fontsize=10)

    fig.text(0.065, 0.935, "JVM faker generation latency", fontsize=24, weight="bold", color=text_color)
    fig.text(0.065, 0.885, "One reusable generator per workload", fontsize=11, color=muted)
    legend = [
        Line2D([], [], color=color, marker=marker, linestyle="none", label=label, markersize=7)
        for _, label, color, marker in LIBRARIES
    ]
    fig.legend(handles=legend, loc="upper left", bbox_to_anchor=(0.058, 0.855), ncol=4,
               frameon=False, fontsize=10, labelcolor=text_color)
    ax.set_xlabel("Average microseconds per call · log scale · lower is better", labelpad=15,
                  fontsize=10, color=muted)

    fig.savefig(output, dpi=160, facecolor=background)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Plot the four JVM faker JMH results")
    parser.add_argument("results", type=Path, help="Directory containing the four JMH JSON files")
    parser.add_argument("output", type=Path, help="Output PNG path")
    args = parser.parse_args()
    plot(args.results, args.output)
