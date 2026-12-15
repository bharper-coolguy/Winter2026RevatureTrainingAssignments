export {};

// Create the log decorator
function log(originalMethod: any, context: ClassMethodDecoratorContext) {
    const methodName = String(context.name);

    // Return a replacement function that logs, then calls originalMethod
    return function (this: any, ...args: any[]) {
        let argsStr = "";
        args.forEach((arg) => argsStr += arg + " ");
        console.log(`Calling ${methodName} with arguments: ${argsStr}`);
        const result = originalMethod.call(this, ...args);
        console.log(`Result: ${originalMethod.call(this, ...args)}`);
        return result;
    };
}

// Create the Calculator class
class Calculator {

    @log
    add(a: number, b: number) : number {
        return a + b;
    }

    @log
    multiply (a: number, b: number) : number {
        return a * b;
    }

    @log
    subtract (a: number, b: number) : number {
        return a-b;
    }
}

// Call the methods
let calc : Calculator = new Calculator();
calc.add(10, 20);
calc.multiply(4,5);
calc.subtract(10,6);

// Note that this article: https://wempe.dev/blog/typescript-decorators-basics#method-decorator-logging was extremely helpful, given that we weren't taught anything about how to use
// decorators today.