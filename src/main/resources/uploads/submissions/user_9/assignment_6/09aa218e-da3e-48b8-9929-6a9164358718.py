import numpy as np
import matplotlib.pyplot as plt
#Финальная версия
# 1. Исходные данные
x = np.arange(1, 21)
y = x.copy()
m = len(x)

# Визуализация данных и аппроксимирующих прямых
theta1_values = np.linspace(0, 2, 5)
plt.figure(figsize=(10, 4))

plt.subplot(1, 2, 1)
plt.scatter(x, y, alpha=0.7, label='Данные')
for theta1 in theta1_values:
    h = theta1 * x
    plt.plot(x, h, label=f'θ₁={theta1:.1f}')
plt.xlabel('x'); plt.ylabel('y'); plt.legend()

# Функционал ошибки
theta1_range = np.linspace(0, 2, 100)
J_values = [np.sum((theta1 * x - y)**2) / (2*m) for theta1 in theta1_range]

plt.subplot(1, 2, 2)
plt.plot(theta1_range, J_values)
theta1_min = theta1_range[np.argmin(J_values)]
plt.axvline(theta1_min, color='r', linestyle='--', label=f'θ₁_min={theta1_min:.2f}')
plt.xlabel('θ₁'); plt.ylabel('J(θ₁)'); plt.legend()

plt.tight_layout()
plt.show()

# 2. Зашумленные данные
np.random.seed(42)
y_noisy = y + np.random.uniform(-2, 2, size=m)

plt.figure(figsize=(10, 4))

plt.subplot(1, 2, 1)
plt.scatter(x, y_noisy, alpha=0.7, label='Зашумленные данные')
for theta1 in theta1_values:
    h = theta1 * x
    plt.plot(x, h, label=f'θ₁={theta1:.1f}')
plt.xlabel('x'); plt.ylabel('y'); plt.legend()

# Функционал ошибки для зашумленных данных
J_noisy = [np.sum((theta1 * x - y_noisy)**2) / (2*m) for theta1 in theta1_range]

plt.subplot(1, 2, 2)
plt.plot(theta1_range, J_noisy)
theta1_min_noisy = theta1_range[np.argmin(J_noisy)]
plt.axvline(theta1_min_noisy, color='r', linestyle='--', label=f'θ₁_min={theta1_min_noisy:.2f}')
plt.xlabel('θ₁'); plt.ylabel('J(θ₁)'); plt.legend()

plt.tight_layout()
plt.show()