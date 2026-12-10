function multiply(x, y){
    return x*y;
}

function add(x,y){
    return x+y;
}

function subtract(x, y){
    return x-y;
}

function divide(x,y){
    return x/y;
}

function Calculator(x,y, operation){
    console.log(`Performing ${operation.name} with x=${x} and y=${y} in Calculator.`);
    return operation(x,y);
}

//Call the operations and print them
console.log(`5 + 5 = ${Calculator(5,5,add)}`);
console.log(`5 * 5 = ${Calculator(5,5, multiply)}`);
console.log(`5 - 5 = ${Calculator(5,5, subtract)}`);
console.log(`5 / 5 = ${Calculator(5,5, divide)}`);