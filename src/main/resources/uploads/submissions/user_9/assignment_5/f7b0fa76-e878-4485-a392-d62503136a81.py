import numpy as np
import matplotlib.pyplot as plt

data = np.genfromtxt('ex1data2.txt', delimiter=',')
X = data[:, :2]
y = data[:, 2]

# Min-Max нормировка [0, 1]
def min_max_norm(X):
    X_min = np.min(X, axis=0)
    X_max = np.max(X, axis=0)
    return (X - X_min) / (X_max - X_min)

# Z-score нормировка (среднее=0, СКО=1)
def z_score_norm(X):
    mean = np.mean(X, axis=0)  # среднее
    std = np.std(X, axis=0)    # СКО (стандартное отклонение)
    return (X - mean) / std

# Нормировка к [-1, 1]
def range_norm(X):
    X_min = np.min(X, axis=0)
    X_max = np.max(X, axis=0)
    center = (X_max + X_min) / 2
    range_val = (X_max - X_min) / 2
    return (X - center) / range_val

X_minmax = min_max_norm(X)
X_zscore = z_score_norm(X)
X_range = range_norm(X)

print("ПРОВЕРКА НОРМИРОВКИ")
print("Min-Max [0,1]:")
print(f"  Минимумы: {np.min(X_minmax, axis=0)}")
print(f"  Максимумы: {np.max(X_minmax, axis=0)}")

print("\nZ-score (среднее=0, СКО=1):")
print(f"  Средние: {np.mean(X_zscore, axis=0)}")
print(f"  СКО: {np.std(X_zscore, axis=0)}")

print("\nДиапазон [-1,1]:")
print(f"  Минимумы: {np.min(X_range, axis=0)}")
print(f"  Максимумы: {np.max(X_range, axis=0)}")

plt.figure(figsize=(15, 10))
plt.subplot(2, 2, 1)
plt.scatter(X[:, 0], X[:, 1], alpha=0.7, color='blue')
plt.title('Исходные данные')
plt.xlabel('Скорость оборота')
plt.ylabel('Кол-во передач')
plt.grid(True)

# Min-Max
plt.subplot(2, 2, 2)
plt.scatter(X_minmax[:, 0], X_minmax[:, 1], alpha=0.7, color='red')
plt.title('Min-Max нормировка [0,1]')
plt.xlabel('Нормированная площадь')
plt.ylabel('Нормированные комнаты')
plt.grid(True)

# Z-score
plt.subplot(2, 2, 3)
plt.scatter(X_zscore[:, 0], X_zscore[:, 1], alpha=0.7, color='green')
plt.title('Z-score нормировка')
plt.xlabel('Нормированная площадь')
plt.ylabel('Нормированные комнаты')
plt.grid(True)

# Диапазонная
plt.subplot(2, 2, 4)
plt.scatter(X_range[:, 0], X_range[:, 1], alpha=0.7, color='purple')
plt.title('Диапазонная нормировка [-1,1]')
plt.xlabel('Нормированная площадь')
plt.ylabel('Нормированные комнаты')
plt.grid(True)

plt.tight_layout()
plt.show()

print("1. Min-Max: сжимает данные в диапазон [0, 1]")
print("2. Z-score: делает среднее = 0, СКО = 1")
print("3. Диапазонная: сжимает данные в [-1, 1]")
print("Все методы успешно работают!")