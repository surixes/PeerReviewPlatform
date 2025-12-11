function qsort(a) {
    if (a.length <= 1) return a;
    const pivot = a[Math.floor(a.length / 2)];
    const left = a.filter(x => x < pivot);
    const mid = a.filter(x => x === pivot);
    const right = a.filter(x => x > pivot);
    return [...left, ...mid, ...right];
}

console.log(qsort([7, 2, 9, 1, 5]));
