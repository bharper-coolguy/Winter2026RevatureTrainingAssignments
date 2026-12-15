class Stack<T> {
    private items : T[];
    constructor() {
        this.items = [];
    }
    push(item : T) {
        this.items.push(item);
    }
    pop() : T | undefined{
        if (this.items.length === 0) {
            return undefined;
        }
        return this.items.pop();
    }
    display() : string {
        let contents = "[";
        this.items.forEach((ele) => contents += ele + ", ");
        return contents.slice(0, contents.length - 2) + "]";
    }
}

let numStack : Stack<number> = new Stack();
let strStack : Stack<string> = new Stack();

for(let i = 0; i < 10; i++) {
    numStack.push(2 ** i);
}
strStack.push("Hello");
strStack.push("World");
strStack.push("I");
strStack.push("Contain");
strStack.push("Strings!");
console.log(numStack.display());
console.log(strStack.display());
console.log(numStack.pop());