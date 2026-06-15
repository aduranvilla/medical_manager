<script setup>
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

ChartJS.register(
    ArcElement,
    BarElement,
    CategoryScale,
    LinearScale,
    Legend,
    Tooltip
);

const chartColors = {
  Administradores: "#f59e0b",
  Canceladas: "#ef4444",
  Citas: "#2563eb",
  Completadas: "#14b8a6",
  Informes: "#f59e0b",
  Mensajes: "#0f766e",
  Pacientes: "#2563eb",
  Profesionales: "#14b8a6",
  Programadas: "#2563eb",
  Pruebas: "#ef4444",
  Recetas: "#14b8a6",
  Vacunas: "#7c3aed"
};

const fallbackColor = "#2563eb";

const props = defineProps({
  title: {
    type: String,
    required: true
  },
  items: {
    type: Array,
    default: function () {
      return [];
    }
  },
  type: {
    type: String,
    default: "bar"
  },
  horizontal: {
    type: Boolean,
    default: false
  }
});

const isBarChart = computed(function () {
  return props.type === "bar";
});

const isDoughnutChart = computed(function () {
  return props.type === "doughnut";
});

const chartData = computed(function () {
  const labels = props.items.map(function (item) {
    return item.label;
  });
  const values = props.items.map(function (item) {
    return item.value;
  });
  const backgroundColors = props.items.map(function (item) {
    return chartColors[item.label] || fallbackColor;
  });
  let borderRadius = 0;
  if (isBarChart.value) {
    borderRadius = 8;
  }
  return {
    labels: labels,
    datasets: [
      {
        label: props.title,
        data: values,
        backgroundColor: backgroundColors,
        borderRadius: borderRadius,
        borderWidth: 0
      }
    ]
  };
});

const chartOptions = computed(function () {
  const options = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: isDoughnutChart.value,
        position: "bottom"
      },
      tooltip: {
        callbacks: {
          label: function (context) {
            return context.label + ": " + context.raw;
          }
        }
      }
    }
  };

  if (isBarChart.value) {
    options.indexAxis = "x";
    if (props.horizontal) {
      options.indexAxis = "y";
    }
    options.scales = {
      x: {
        beginAtZero: true,
        ticks: {
          precision: 0
        }
      },
      y: {
        beginAtZero: true,
        ticks: {
          precision: 0
        }
      }
    };
  }

  return options;
});

const hasData = computed(function () {
  return props.items.some(function (item) {
    return item.value > 0;
  });
});
</script>

<template>
  <article class="card admin-chart-card">
    <h2>{{ title }}</h2>
    <div class="admin-chart-frame" v-if="hasData">
      <Doughnut
          v-if="isDoughnutChart"
          :data="chartData"
          :options="chartOptions"
      />
      <Bar
          v-else
          :data="chartData"
          :options="chartOptions"
      />
    </div>
    <p class="empty" v-else>
      No hay datos suficientes para mostrar la gráfica.
    </p>
  </article>
</template>
