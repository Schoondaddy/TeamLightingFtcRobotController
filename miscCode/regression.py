import numpy as np
import pandas as pd
import time
from pathlib import Path

start = time.perf_counter()
data_frame = pd.read_csv(Path(__file__).parent / "data" / "shots (1).csv")

x = data_frame.iloc[:,2] # column 3

for i in (0,1): #Columns 1 and 2
    y = data_frame.iloc[:,i]
    coeffs = np.polyfit(x,y,4)
    poly_func = np.poly1d(coeffs)

    y_pred = poly_func(x)

    ss_res = np.sum((y - y_pred) ** 2)
    ss_tot = np.sum((y - np.mean(y)) ** 2)
    r_squared = 1 - (ss_res / ss_tot)
    for k, c in enumerate(coeffs, start=1):
        print(f"V{k}: {c}", end=" ")
    print(f"R^2 {r_squared}")

    print(data_frame.columns[i])


end = time.perf_counter()
print(f"Elapsed time: {end - start:.4f} seconds")
