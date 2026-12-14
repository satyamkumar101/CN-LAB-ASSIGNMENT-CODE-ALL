class ArrayData {

    int[] arr;

    ArrayData(int[] arr) {
        this.arr = arr;
    }

    String serialize() {

        StringBuilder sb = new StringBuilder();

        sb.append(arr.length);

        for (int i = 0; i < arr.length; i++) {
            sb.append("|");
            sb.append(arr[i]);
        }

        return sb.toString();
    }

    static ArrayData deserialize(String line) {

        String[] parts = line.split("\\|", -1);

        int n = Integer.parseInt(parts[0]);

        if (parts.length != n + 1) {
            throw new IllegalArgumentException(
                    "Invalid array format"
            );
        }

        int[] arr = new int[n];

        for (int i = 0; i < n; i++) {
            arr[i] = Integer.parseInt(parts[i + 1]);
        }

        return new ArrayData(arr);
    }
}