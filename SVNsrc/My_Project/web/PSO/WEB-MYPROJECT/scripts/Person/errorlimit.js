function error(){
    this.doOnload = function(){
        function waitForElement(selector, callback){
            const interval = setInterval(function(){
                const el = document.querySelector(selector);
                if(el){
                    clearInterval(interval);
                    callback(el);
                }
            }, 300);  // 0.3 ms
        }

        function applyValidation(selector, validation, errorText){
            waitForElement(selector, function(input){
                let errorMsg = input.parentNode.querySelector(".custom-error-msg");
                if (!errorMsg) {
                    errorMsg = document.createElement("div");
                    errorMsg.className = "custom-error-msg";
                    errorMsg.style.color = "red";
                    errorMsg.style.fontSize = "12px";
                    errorMsg.style.marginTop = "4px";
                    input.parentNode.appendChild(errorMsg);
                }

                function validateField() {
                    const value = input.value.trim();
                    if(!validation(value)) {
                        input.style.border = "2px solid red";
                        errorMsg.innerText = errorText;
                    }
                    else {
                        input.style.border = "2px solid green";
                        errorMsg.innerText = "";
                    }
                }

                input.addEventListener("input", validateField);
                input.addEventListener("change", validateField);

            });
        }

        applyValidation('#pr0_firstname', v => /^[A-Za-z]+$/.test(v), "Enter valid first name");
        applyValidation('#pr0_lastname', v => /^[A-Za-z]+$/.test(v), "Enter valid last name");
        applyValidation('#pr0_emailid', v => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v), "Enter valid email");
        applyValidation('#pr0_mobile', v => /^[0-9]{10}$/.test(v), "Enter valid 10-digit mobile");
        applyValidation('#pr0_address', v => v.length >= 5, "Address must be at least 5 characters");
        applyValidation('#pr0_dob', v => v !== "", "Please select a valid date");
    }
}


var error = new error();
    window.onload = function(){
    error.doOnload();
};