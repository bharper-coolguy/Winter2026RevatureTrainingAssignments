async function postClicked(){
    let inId = document.getElementById("idEntry").value;
    let st = document.getElementById("status");
    try {
        getPostAsync(inId);
    } catch (error){
        console.log(error.message);
    }
}

// As it happens, I had already written task 7 using async/await.
async function getPostAsync(id){
    const results = document.getElementById("result");
    const st = document.getElementById("status");
    st.textContent = "Loading..."
    try {
        const res = await fetch(`https://jsonplaceholder.typicode.com/posts/${id}`);
        if (! res.ok) {
            st.textContent = "Post not found (404)";
            return new Error(`Response status : ${res.status}`);
        }
        let post = await res.json();

        let postDiv = document.createElement("div");

        let postTitle = document.createElement("h2");
        postTitle.textContent = post.title;
        postDiv.appendChild(postTitle);

        let postBody = document.createElement("p");
        postBody.textContent = post.body;
        postDiv.appendChild(postBody);

        results.appendChild(postDiv);
    } catch (error){

    } finally{
        st.textContent = "";
    }
}

async function load123(){
    const titles123 = document.getElementById("titles123");
    for (let i = 1; i <=3; i++) {
        const res = await fetch(`https://jsonplaceholder.typicode.com/posts/${i}`);
        let post = await res.json();
        
        let title = document.createElement("h2");
        title.textContent = post.title;
        titles123.appendChild(title);
    }
}