import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import {
  NavBar, Tabbar, TabbarItem, Button, Field, Cell, CellGroup, Icon, Tag,
  List, PullRefresh, Dialog, Uploader, Empty, Form, Divider, Grid, GridItem
} from 'vant'
import 'vant/lib/index.css'

const app = createApp(App)

;[
  NavBar, Tabbar, TabbarItem, Button, Field, Cell, CellGroup, Icon, Tag,
  List, PullRefresh, Dialog, Uploader, Empty, Form, Divider, Grid, GridItem
].forEach(c => app.use(c))

app.use(router)
app.mount('#app')
