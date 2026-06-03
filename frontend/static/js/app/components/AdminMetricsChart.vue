<script>
import { computed } from "vue";
import { Bar, Doughnut } from "vue-chartjs";
import {
	ArcElement,
	BarElement,
	CategoryScale,
	Chart as ChartJS,
	Legend,
	LinearScale,
	Tooltip
} from "chart.js";

ChartJS.register(ArcElement, BarElement, CategoryScale, LinearScale, Legend, Tooltip);

const palette = ["#2563eb", "#14b8a6", "#f59e0b", "#ef4444", "#7c3aed", "#0f766e"];

export default {
	components: {
		Bar,
		Doughnut
	},
	props: {
		title: {
			type: String,
			required: true
		},
		items: {
			type: Array,
			default: () => []
		},
		type: {
			type: String,
			default: "bar"
		},
		horizontal: {
			type: Boolean,
			default: false
		}
	},
	setup(props) {
		const chartData = computed(() => ({
			labels: props.items.map((item) => item.label),
			datasets: [{
				label: props.title,
				data: props.items.map((item) => item.value),
				backgroundColor: props.items.map((_item, index) => palette[index % palette.length]),
				borderRadius: props.type === "bar" ? 8 : 0,
				borderWidth: 0
			}]
		}));

		const chartOptions = computed(() => ({
			responsive: true,
			maintainAspectRatio: false,
			indexAxis: props.horizontal ? "y" : "x",
			plugins: {
				legend: {
					display: props.type === "doughnut",
					position: "bottom",
					labels: {
						boxWidth: 12,
						color: "#334155",
						font: {
							size: 12
						}
					}
				},
				tooltip: {
					callbacks: {
						label: (context) => `${context.label}: ${context.raw}`
					}
				}
			},
			scales: props.type === "doughnut" ? {} : {
				x: {
					beginAtZero: true,
					grid: {
						color: "#e5edf6"
					},
					ticks: {
						precision: 0,
						color: "#64748b"
					}
				},
				y: {
					beginAtZero: true,
					grid: {
						display: props.horizontal
					},
					ticks: {
						precision: 0,
						color: "#64748b"
					}
				}
			}
		}));

		const hasData = computed(() => props.items.some((item) => item.value > 0));

		return {
			chartData,
			chartOptions,
			hasData
		};
	}
};
</script>

<template>
	<article class="card admin-chart-card">
		<h2>{{ title }}</h2>
		<div class="admin-chart-frame" v-if="hasData">
			<Doughnut v-if="type === 'doughnut'" :data="chartData" :options="chartOptions" />
			<Bar v-else :data="chartData" :options="chartOptions" />
		</div>
		<p class="empty" v-else>No hay datos suficientes para mostrar la gr&aacute;fica.</p>
	</article>
</template>
