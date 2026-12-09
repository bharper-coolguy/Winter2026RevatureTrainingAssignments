function arrayOps(arr){
    // Add all numbers in the array
    let sum = arr.reduce((sum, n) => sum + n, 0);
    console.log(`The sum of all numbers in the array is ${sum}`);

    // Find the largest number in the array
    let largest = arr[0];
    for (let i = 1; i < arr.length; i++) {
        if (arr[i] > largest) {
            largest = arr[i];
        }
    }
    console.log(`The largest number in the array is ${largest}`);

    // Filter to only even numbers
    let evens = arr.filter((n) => (n % 2) == 0);
    console.log(`The array filtered for only even numbers is ${evens}`);
}

// A couple of sample uses of the function
arrayOps([1,2,3,4,5,6,7,8,9,10])
arrayOps([100, 50, 25, 10, 5, 2, 1])