MYANMAR TIMBER MANAGER - Android Source Project
ဗားရှင်း 1.0

ပါဝင်သော လုပ်ဆောင်ချက်များ
- သစ်အမျိုးအစား ရွေးချယ်ခြင်း
- အဝယ် / အရောင်း မှတ်တမ်းသွင်းခြင်း
- CFT တွက်ချက်ခြင်း: အထူ(လက်မ) × အနံ(လက်မ) × အလျား(ပေ) × အရေအတွက် ÷ 144
- တန် (Ton) အလိုက် ဈေးနှုန်းတွက်ခြင်း
- ဖုန်းအတွင်း SQLite ဖြင့် မှတ်တမ်းသိမ်းခြင်း
- CFT နှင့် Ton လက်ကျန် သီးခြားပြခြင်း
- CSV ဖိုင်ထုတ်ခြင်း (Excel ဖြင့် ဖွင့်နိုင်)

APK တည်ဆောက်ရန်
1. ကွန်ပျူတာတွင် Android Studio တပ်ဆင်ပါ။
2. ဤ ZIP ဖိုင်ကို Extract လုပ်ပါ။
3. Android Studio > Open > MyanmarTimberManager folder ကိုရွေးပါ။
4. Gradle Sync ပြီးပါက Build > Build Bundle(s) / APK(s) > Build APK(s) ကိုနှိပ်ပါ။
5. app/build/outputs/apk/debug/app-debug.apk ကို ရယူပါ။
6. APK ကို Android ဖုန်းသို့ ပို့ပြီး Install လုပ်ပါ။

မှတ်ချက်
ဤ ZIP သည် Android Studio source project ဖြစ်ပြီး APK binary မဟုတ်ပါ။
ဤ runtime တွင် Android SDK/Gradle build environment မရှိသဖြင့် APK ကို ဤနေရာမှ compile မလုပ်နိုင်ပါ။
ဖုန်းထဲက app data သည် app ကို uninstall လုပ်လျှင် ပျက်နိုင်သည်။ အရေးကြီးစာရင်းများကို CSV export ဖြင့် backup လုပ်ပါ။
Ton မှ CFT ပြောင်းလဲမှုနှုန်းသည် သစ်အမျိုးအစား၊ အစိုဓာတ်၊ တိုင်းတာမှုစံနှုန်းအလိုက် ကွာခြားနိုင်သောကြောင့် တန်နှင့် CFT ကို သီးခြားထားရှိထားသည်။

ဖုန်းတစ်လုံးတည်းဖြင့် Cloud APK Build လုပ်ရန်
1. GitHub အကောင့်တစ်ခုဖွင့်ပါ (Gmail ဖြင့်ဖွင့်နိုင်သည်)။
2. GitHub တွင် repository အသစ်တစ်ခုဖန်တီးပါ။
3. ZIP ကိုဖြည်ပြီး အတွင်းရှိဖိုင်များကို repository သို့တင်ပါ။ .github folder ကိုလည်း မကျန်စေပါနှင့်။
4. Actions tab > Build Android APK > Run workflow ကိုနှိပ်ပါ။
5. Build အောင်မြင်ပါက workflow run အောက်ရှိ Artifacts မှ MYANMAR-TIMBER-MANAGER-APK ကို download လုပ်ပါ။
6. ZIP ကိုဖြည်ပြီး app-debug.apk ကို Samsung ဖုန်းတွင်ဖွင့်ကာ Install လုပ်ပါ။
