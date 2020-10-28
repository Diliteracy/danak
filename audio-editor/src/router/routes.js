
const routes = [
    {
        path: '',
        component: () => import('layouts/MainLayout.vue'),
        children: [
            {
                name: 'empty',
                path: '',
                component: () => import('pages/Empty.vue'),
                children: [
                    {
                        name: 'story',
                        path: ':story',
                        component: () => import('pages/Story.vue'),
                        children: [
                            {
                                name: 'paragraph',
                                path: ':paragraphId',
                                component: () => import('pages/Paragraph.vue'),
                            }
                        ]
                    }
                ]
            }
        ]
    }
]

// Always leave this as last one
if (process.env.MODE !== 'ssr') {
    routes.push({
        path: '*',
        component: () => import('pages/Error404.vue')
    })
}

export default routes
